package ru.itis.astro.mapper;

import ru.itis.astro.model.Order;
import java.sql.ResultSet;
import java.sql.SQLException;

public class OrderMapper implements RowMapper<Order> {
    @Override
    public Order mapRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getLong("id"));
        o.setClientId(rs.getLong("client_id"));
        o.setServiceId(rs.getLong("service_id"));
        o.setMatrixId(rs.getLong("matrix_id"));
        o.setPriceAtPurchase(rs.getBigDecimal("price_at_purchase"));
        o.setClientQuestion(rs.getString("client_question"));
        o.setMasterResponse(rs.getString("master_response"));
        o.setStatus(rs.getString("status"));
        if (rs.getTimestamp("created_at") != null) {
            o.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        return o;
    }
}
