DROP TABLE IF EXISTS orders CASCADE;
DROP TABLE IF EXISTS destiny_matrices CASCADE;
DROP TABLE IF EXISTS astro_services CASCADE;
DROP TABLE IF EXISTS master_specializations CASCADE;
DROP TABLE IF EXISTS specializations CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS arcana_handbook CASCADE;

--справочник старших арканов(3НФ)
CREATE TABLE arcana_handbook (
    arcana_number INT PRIMARY KEY CHECK ( arcana_number BETWEEN 1 and 22),
    title         VARCHAR(100) NOT NULL UNIQUE,
    element       VARCHAR(20)  NOT NULL CHECK ( element IN ('FIRE', 'WATER', 'AIR', 'EARTH') ),
    short_meaning TEXT         NOT NULL
);

--пользователь
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN('CLIENT', 'MASTER', 'ADMIN')),
    birth_date DATE NOT NULL,
    bio TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

--справочник эзо направлений
CREATE TABLE specializations (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    resonant_arcana INT NOT NULL REFERENCES arcana_handbook(arcana_number)
);

--мастер (связь многие ко многим)
CREATE TABLE master_specializations (
    master_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    specialization_id BIGINT NOT NULL REFERENCES specializations(id) ON DELETE CASCADE,
    PRIMARY KEY KEY (master_id, specialization_id)
);

--услуги мастера(для crud)
CREATE TABLE astro_services (
    id BIGSERIAL PRIMARY KEY,
    master_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    specialization_id BIGINT NOT NULL REFERENCES specializations(id) ON DELETE RESTRICT,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    price NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

--рассчет для матрицы
CREATE TABLE destiny_matrices (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    label VARCHAR(100) NOT NULL DEFAULT 'Моя Матрица',
    birth_date DATE NOT NULL,
    portrait_arcana INT NOT NULL REFERENCES arcana_handbook(arcana_number),
    talent_arcana INT NOT NULL REFERENCES arcana_handbook(arcana_number),
    material_arcana INT NOT NULL REFERENCES arcana_handbook(arcana_number),
    comfort_zone_arcana INT NOT NULL REFERENCES arcana_handbook(arcana_number),
    karmic_tail_1 INT NOT NULL REFERENCES arcana_handbook(arcana_number),
    karmic_tail_2 INT NOT NULL REFERENCES arcana_handbook(arcana_number),
    karmic_tail_3 INT NOT NULL REFERENCES arcana_handbook(arcana_number),
    calculated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

--заказы клиента
CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    client_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    service_id BIGINT NOT NULL REFERENCES astro_services(id) ON DELETE RESTRICT,
    matrix_id BIGINT NOT NULL REFERENCES destiny_matrices(id) ON DELETE RESTRICT,
    price_at_purchase NUMERIC(10, 2) NOT NULL CHECK (price_at_purchase >= 0),
    client_question TEXT NOT NULL,
    master_response TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

--заполнение справочника на 22 аркана
INSERT INTO arcana_handbook (arcana_number, title, element, short_meaning) VALUES
(1,  'Маг',                    'AIR',   'Лидерство, инициатива, сила мысли и мастерство'),
(2,  'Верховная Жрица',        'WATER', 'Интуиция, тайные знания, дипломатия и эмпатия'),
(3,  'Императрица',            'EARTH', 'Изобилие, творчество, плодородие и материальный успех'),
(4,  'Император',              'FIRE',  'Власть, структура, контроль и ответственность'),
(5,  'Иерофант',               'EARTH', 'Традиции, обучение, наставничество и духовный закон'),
(6,  'Влюбленные',             'AIR',   'Выбор сердцем, отношения, партнерство и красота'),
(7,  'Колесница',              'FIRE',  'Движение к цели, победа, скорость и карьера'),
(8,  'Справедливость',         'AIR',   'Кармический баланс, честность, закон причины и следствия'),
(9,  'Отшельник',              'EARTH', 'Мудрость, глубина, самопознание и интеллектуальный труд'),
(10, 'Колесо Фортуны',         'FIRE',  'Удача, потоковость, цикличность жизни и легкие деньги'),
(11, 'Сила',                   'FIRE',  'Потенциал, страсть, выносливость и управление энергией'),
(12, 'Повешенный',             'WATER', 'Служение, нестандартный взгляд, милосердие и психология'),
(13, 'Смерть и Трансформация', 'WATER', 'Перемены, обновление, отсечение лишнего и смелость'),
(14, 'Умеренность',            'WATER', 'Гармония, искусство, исцеление души и терпение'),
(15, 'Дьявол',                 'FIRE',  'Харизма, большие финансы, проверка искушениями и магнетизм'),
(16, 'Башня',                  'FIRE',  'Духовное пробуждение, перестройка жизни и прорыв'),
(17, 'Звезда',                 'AIR',   'Яркость, талант, популярность, вдохновение и сцена'),
(18, 'Луна',                   'WATER', 'Глубинное подсознание, эзотерика, магия притяжения и сны'),
(19, 'Солнце',                 'FIRE',  'Процветание, радость, общественное признание и щедрость'),
(20, 'Страшный Суд',           'AIR',   'Связь с родом, семейные системы, яснознание и призвание'),
(21, 'Мир',                    'EARTH', 'Глобальные масштабы, заграница, свобода и миротворчество'),
(22, 'Шут',                    'AIR',   'Свобода от рамок, обнуление, гениальность и легкость');

--заполнение специализаций
INSERT INTO specializations (name, description, resonant_arcana) VALUES
('Матрица судьбы', 'Полная расшифровка личного квадрата, предназначения и денежного канала по 22 арканам', 8),
('Таро разбор на отношения', 'Глубокий анализ совместимости партнеров и перспектив союза', 6),
('Кармическая астрология', 'Проработка кармического хвоста и родовых сценариев прошлого', 20),
('Таро разбор на карьеру и финансы', 'Раскрытие денежного кода, поиск талантов и масштабирование дохода', 15);