package com.example.backend.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Repository
public class DenylistRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Refresh the local denylist cache using batch update for improved performance.
    @Transactional
    public void refreshDenylist(List<String> urls) {
        jdbcTemplate.update("DELETE FROM denylist");

        if (urls.isEmpty()) {
            return;
        }

        // Build a multi-row insert statement
        StringBuilder sqlBuilder = new StringBuilder("INSERT INTO denylist(url, fetched_at) VALUES ");
        Object[] params = new Object[urls.size()];

        for (int i = 0; i < urls.size(); i++) {
            sqlBuilder.append("(?, NOW())");
            if (i < urls.size() - 1) {
                sqlBuilder.append(", ");
            }
            params[i] = urls.get(i);
        }

        jdbcTemplate.update(sqlBuilder.toString(), params);
    }


    // Optionally, you can retrieve the cached denylist (if needed elsewhere)
    public List<String> getDenylist() {
        String sql = "SELECT url FROM denylist";
        return jdbcTemplate.queryForList(sql, String.class);
    }

    // Get the most recent refresh timestamp
    public LocalDateTime getLastRefreshTime() {
        String sql = "SELECT MAX(fetched_at) FROM denylist";
        Timestamp timestamp = jdbcTemplate.queryForObject(sql, Timestamp.class);
        return (timestamp != null) ? timestamp.toLocalDateTime() : null;
    }
}
