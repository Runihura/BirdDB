package com.avilist.api;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DatabaseController {

    // JdbcTemplate handles database queries.
    private final JdbcTemplate jdbc;

    // Spring automatically provides the JdbcTemplate dependency.
    public DatabaseController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

/* GET /api/health/db
Checks whether the API can successfully communicate with MySQL.
200 OK - Database connection is successful.
503 Service Unavailable - Database connection failed.
 */
    @GetMapping("/api/health/db")
    public ResponseEntity<Map<String, String>> checkDatabase() {

        try {
            // Execute a simple query to test the database connection.
            jdbc.queryForObject("SELECT 1", Integer.class);

            return ResponseEntity.ok(
                Map.of("status", "connected")
            );
        }
        catch (Exception e) {
            // Return an error if the database cannot be reached.
            return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("status", "disconnected"));
        }
    }
}
