package com.example.demo.repository;

import com.example.demo.model.Feature;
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
public class JdbcFeatureRepository implements FeatureRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Feature> rowMapper = (rs, rowNum) -> new Feature(
            rs.getLong("id"),
            rs.getString("name")
    );

    public JdbcFeatureRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Feature> findAll() {
        return jdbcTemplate.query("SELECT * FROM feature ORDER BY name", rowMapper);
    }

    @Override
    public Optional<Feature> findById(Long id) {
        List<Feature> list = jdbcTemplate.query("SELECT * FROM feature WHERE id = ?", rowMapper, id);
        return list.stream().findFirst();
    }

    @Override
    public Feature save(Feature feature) {
        String sql = "INSERT INTO feature (name) VALUES (?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, feature.getName());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key != null) {
            feature.setId(key.longValue());
        }
        return feature;
    }
}
