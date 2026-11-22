package ru.itis.astro.mapper;

import ru.itis.astro.model.AstroServiceItem;

import java.sql.ResultSet;
import java.sql.SQLException;

public class AstroServiceMapper implements RowMapper<AstroServiceItem> {
    @Override
    public AstroServiceItem mapRow(ResultSet rs) throws SQLException {
        AstroServiceItem item = new AstroServiceItem();
        item.setId(rs.getLong("id"));
        item.setMasterId(rs.getLong("master_id"));
        item.setSpecializationId(rs.getLong("specialization_id"));
        item.setTitle(rs.getString("title"));
        item.setDescription(rs.getString("description"));
        item.setPrice(rs.getBigDecimal("price"));
        item.setActive(rs.getBoolean("is_active"));
        if (rs.getTimestamp("created_at") != null) {
            item.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        return item;
    }
}