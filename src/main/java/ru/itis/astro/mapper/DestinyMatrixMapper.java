package ru.itis.astro.mapper;

import ru.itis.astro.model.DestinyMatrix;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DestinyMatrixMapper implements RowMapper<DestinyMatrix> {
    @Override
    public DestinyMatrix mapRow(ResultSet rs) throws SQLException {
        DestinyMatrix m = new DestinyMatrix();
        m.setId(rs.getLong("id"));
        long userId = rs.getLong("user_id");
        m.setUserId(rs.wasNull() ? null : userId);
        m.setLabel(rs.getString("label"));
        if (rs.getDate("birth_date") != null) {
            m.setBirthDate(rs.getDate("birth_date").toLocalDate());
        }
        m.setPortraitArcana(rs.getInt("portrait_arcana"));
        m.setTalentArcana(rs.getInt("talent_arcana"));
        m.setMaterialArcana(rs.getInt("material_arcana"));
        m.setComfortZoneArcana(rs.getInt("comfort_zone_arcana"));
        m.setKarmicTail1(rs.getInt("karmic_tail_1"));
        m.setKarmicTail2(rs.getInt("karmic_tail_2"));
        m.setKarmicTail3(rs.getInt("karmic_tail_3"));
        if (rs.getTimestamp("calculated_at") != null) {
            m.setCalculatedAt(rs.getTimestamp("calculated_at").toLocalDateTime());
        }
        return m;
    }
}
