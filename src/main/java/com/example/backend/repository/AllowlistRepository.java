package com.example.backend.repository;

import com.example.backend.model.AllowlistEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class AllowlistRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Insert a single URL into the allowlist
    public void addUrl(String url) {
        String sql = "INSERT IGNORE INTO allowlist(url) VALUES (?)";
        jdbcTemplate.update(sql, url);
    }

    // Retrieve all allowlist entries
    public List<AllowlistEntry> findAll() {
        String sql = "SELECT * FROM allowlist";
        return jdbcTemplate.query(sql, new RowMapper<AllowlistEntry>() {
            @Override
            public AllowlistEntry mapRow(ResultSet rs, int rowNum) throws SQLException {
                AllowlistEntry entry = new AllowlistEntry();
                entry.setId(rs.getInt("id"));
                entry.setUrl(rs.getString("url"));
                return entry;
            }
        });
    }
}
