package com.example.demo.repository;

import com.example.demo.model.Feature;
import com.example.demo.model.Vehicle;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcVehicleRepository implements VehicleRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Vehicle> vehicleRowMapper = (rs, rowNum) -> {
        Vehicle v = new Vehicle();
        v.setId(rs.getLong("id"));
        v.setBrand(rs.getString("brand"));
        v.setModel(rs.getString("model"));
        v.setProductionYear(rs.getInt("production_year"));
        v.setPrice(rs.getDouble("price"));
        v.setStatus(rs.getString("status"));
        long dealerId = rs.getLong("dealer_id");
        if (!rs.wasNull()) {
            v.setDealerId(dealerId);
        }
        v.setDealerName(rs.getString("dealer_name"));
        return v;
    };

    private final RowMapper<Feature> featureRowMapper = (rs, rowNum) ->
            new Feature(rs.getLong("id"), rs.getString("name"));

    public JdbcVehicleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Vehicle> findAll(String search, String status, Long dealerId) {
        StringBuilder sql = new StringBuilder(
                "SELECT v.*, d.name AS dealer_name FROM vehicle v LEFT JOIN dealer d ON v.dealer_id = d.id WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            sql.append(" AND (LOWER(v.brand) LIKE ? OR LOWER(v.model) LIKE ?)");
            String like = "%" + search.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND v.status = ?");
            params.add(status.trim().toUpperCase());
        }
        if (dealerId != null) {
            sql.append(" AND v.dealer_id = ?");
            params.add(dealerId);
        }
        sql.append(" ORDER BY v.id DESC");

        List<Vehicle> vehicles = jdbcTemplate.query(sql.toString(), vehicleRowMapper, params.toArray());
        for (Vehicle v : vehicles) {
            List<Feature> features = findFeaturesByVehicleId(v.getId());
            v.setFeatures(features);
            v.setFeatureIds(features.stream().map(Feature::getId).toList());
        }
        return vehicles;
    }

    @Override
    public Optional<Vehicle> findById(Long id) {
        String sql = "SELECT v.*, d.name AS dealer_name FROM vehicle v LEFT JOIN dealer d ON v.dealer_id = d.id WHERE v.id = ?";
        List<Vehicle> result = jdbcTemplate.query(sql, vehicleRowMapper, id);
        if (result.isEmpty()) {
            return Optional.empty();
        }
        Vehicle v = result.get(0);
        List<Feature> features = findFeaturesByVehicleId(v.getId());
        v.setFeatures(features);
        v.setFeatureIds(features.stream().map(Feature::getId).toList());
        return Optional.of(v);
    }

    @Override
    public Vehicle save(Vehicle vehicle) {
        String sql = "INSERT INTO vehicle (brand, model, production_year, price, status, dealer_id) VALUES (?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, vehicle.getBrand());
            ps.setString(2, vehicle.getModel());
            ps.setInt(3, vehicle.getProductionYear());
            ps.setDouble(4, vehicle.getPrice());
            ps.setString(5, vehicle.getStatus());
            if (vehicle.getDealerId() != null) {
                ps.setLong(6, vehicle.getDealerId());
            } else {
                ps.setNull(6, java.sql.Types.BIGINT);
            }
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key != null) {
            vehicle.setId(key.longValue());
        }
        return vehicle;
    }

    @Override
    public boolean update(Long id, Vehicle vehicle) {
        String sql = "UPDATE vehicle SET brand = ?, model = ?, production_year = ?, price = ?, status = ?, dealer_id = ? WHERE id = ?";
        int rows = jdbcTemplate.update(sql,
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getProductionYear(),
                vehicle.getPrice(),
                vehicle.getStatus(),
                vehicle.getDealerId(),
                id);
        return rows > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM vehicle WHERE id = ?", id) > 0;
    }

    @Override
    public void updateStatus(Long id, String status) {
        jdbcTemplate.update("UPDATE vehicle SET status = ? WHERE id = ?", status, id);
    }

    @Override
    public List<Feature> findFeaturesByVehicleId(Long vehicleId) {
        String sql = "SELECT f.id, f.name FROM feature f "
                + "INNER JOIN vehicle_feature vf ON f.id = vf.feature_id "
                + "WHERE vf.vehicle_id = ? ORDER BY f.name";
        return jdbcTemplate.query(sql, featureRowMapper, vehicleId);
    }

    @Override
    public void replaceVehicleFeatures(Long vehicleId, List<Long> featureIds) {
        jdbcTemplate.update("DELETE FROM vehicle_feature WHERE vehicle_id = ?", vehicleId);
        if (featureIds == null || featureIds.isEmpty()) {
            return;
        }
        for (Long featureId : featureIds) {
            jdbcTemplate.update("INSERT INTO vehicle_feature (vehicle_id, feature_id) VALUES (?, ?)", vehicleId, featureId);
        }
    }
}
