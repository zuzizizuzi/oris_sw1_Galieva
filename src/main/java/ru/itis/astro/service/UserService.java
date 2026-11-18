package ru.itis.astro.service;

import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.itis.astro.model.DestinyMatrix;
import ru.itis.astro.model.User;
import ru.itis.astro.repository.DestinyMatrixRepository;
import ru.itis.astro.repository.UserRepository;

import java.time.LocalDate;
import java.util.Optional;

public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final DestinyMatrixRepository matrixRepository;
    private final MatrixCalculatorService calculatorService;

    public UserService(UserRepository userRepository,
                       DestinyMatrixRepository matrixRepository,
                       MatrixCalculatorService calculatorService) {
        this.userRepository = userRepository;
        this.matrixRepository = matrixRepository;
        this.calculatorService = calculatorService;
    }

    public User register(String name, String email, String plainPassword, String role, LocalDate birthDate, String bio) {
        if (name == null || name.isBlank() || email == null || email.isBlank() || plainPassword == null || plainPassword.length() < 4) {
            throw new IllegalArgumentException("Некорректный email или слишком короткий пароль");
        }
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }

        // Хешируем пароль с солью перед сохранением в PostgreSQL
        String passwordHash = BCrypt.hashpw(plainPassword, BCrypt.gensalt(10));

        User user = new User();
        user.setName(name);
        user.setEmail(email.trim().toLowerCase());
        user.setPasswordHash(passwordHash);
        user.setRole(role != null ? role : "CLIENT");
        user.setBirthDate(birthDate);
        user.setBio(bio);

        user = userRepository.save(user);

        // Бизнес-логика: автоматически генерируем и привязываем первую матрицу владельца
        if (birthDate != null) {
            DestinyMatrix primaryMatrix = calculatorService.calculateMatrix(user.getId(), "Моя натальная карта", birthDate);
            matrixRepository.save(primaryMatrix);
            log.info("Автоматически рассчитана первичная натальная матрица для id={}", user.getId());
        }

        return user;
    }

    public Optional<User> authenticate(String email, String plainPassword) {
        if (email == null || plainPassword == null) {
            return Optional.empty();
        }
        Optional<User> userOpt = userRepository.findByEmail(email.trim().toLowerCase());
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (BCrypt.checkpw(plainPassword, user.getPasswordHash())) {
                log.info("Успешная аутентификация пользователя: {}", email);
                return Optional.of(user);
            }
        }
        log.warn("Неудачная попытка входа для email: {}", email);
        return Optional.empty();
    }
}