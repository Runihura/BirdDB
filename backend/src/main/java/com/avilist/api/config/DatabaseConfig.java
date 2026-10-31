package com.avilist.api.config;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class DatabaseConfig
{
    // Marks this class as a source of Spring application configuration.
    
    /* Creates a JdbcTemplate bean for database operations.
    Spring automatically provides the configured DataSource.
    Returns:
    JdbcTemplate - Object used to execute SQL queries and interact with the database.
     */
    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource)
    {
        // Create a JdbcTemplate using the application's database connection.
        return new JdbcTemplate(dataSource);
    }
}
