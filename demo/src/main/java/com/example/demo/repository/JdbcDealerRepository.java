package com.example.demo.repository;

import com.example.demo.model.Dealer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcDealerRepository implements DealerRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Dealer> rowMapper = (rs, rowNum) -> new Dealer(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("city"),
            rs.getString("phone")
    );

    public JdbcDealerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Dealer> findAll() {
        return jdbcTemplate.query("SELECT * FROM dealer ORDER BY id", rowMapper);
    }

    @Override
    public Optional<Dealer> findById(Long id) {
        List<Dealer> list = jdbcTemplate.query("SELECT * FROM dealer WHERE id = ?", rowMapper, id);
        return list.stream().findFirst();
    }

    @Override
    public Dealer save(Dealer dealer) {
        String sql = "INSERT INTO dealer (name, city, phone) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, dealer.getName());
            ps.setString(2, dealer.getCity());
            ps.setString(3, dealer.getPhone());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key != null) {
            dealer.setId(key.longValue());
        }
        return dealer;
    }

    @Override
    public boolean deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM dealer WHERE id = ?", id) > 0;
    }
}
