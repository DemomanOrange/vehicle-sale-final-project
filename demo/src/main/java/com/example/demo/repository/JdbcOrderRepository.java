package com.example.demo.repository;

import com.example.demo.model.CustomerOrder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcOrderRepository implements OrderRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<CustomerOrder> rowMapper = (rs, rowNum) -> {
        CustomerOrder o = new CustomerOrder();
        o.setId(rs.getLong("id"));
        o.setVehicleId(rs.getLong("vehicle_id"));
        o.setVehicleInfo(rs.getString("vehicle_info"));
        o.setCustomerName(rs.getString("customer_name"));
        o.setCustomerPhone(rs.getString("customer_phone"));
        o.setOrderType(rs.getString("order_type"));
        o.setStatus(rs.getString("status"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            o.setCreatedAt(ts.toLocalDateTime());
        }
        return o;
    };

    public JdbcOrderRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<CustomerOrder> findAll() {
        String sql = "SELECT o.*, CONCAT(v.brand, ' ', v.model, ' (', v.production_year, ')') AS vehicle_info "
                + "FROM customer_order o LEFT JOIN vehicle v ON o.vehicle_id = v.id ORDER BY o.id DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    @Override
    public Optional<CustomerOrder> findById(Long id) {
        String sql = "SELECT o.*, CONCAT(v.brand, ' ', v.model, ' (', v.production_year, ')') AS vehicle_info "
                + "FROM customer_order o LEFT JOIN vehicle v ON o.vehicle_id = v.id WHERE o.id = ?";
        List<CustomerOrder> list = jdbcTemplate.query(sql, rowMapper, id);
        return list.stream().findFirst();
    }

    @Override
    public CustomerOrder save(CustomerOrder order) {
        String sql = "INSERT INTO customer_order (vehicle_id, customer_name, customer_phone, order_type, status) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, order.getVehicleId());
            ps.setString(2, order.getCustomerName());
            ps.setString(3, order.getCustomerPhone());
            ps.setString(4, order.getOrderType());
            ps.setString(5, order.getStatus());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key != null) {
            order.setId(key.longValue());
        }
        return order;
    }

    @Override
    public boolean updateStatus(Long id, String status) {
        return jdbcTemplate.update("UPDATE customer_order SET status = ? WHERE id = ?", status, id) > 0;
    }
}
