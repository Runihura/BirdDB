package com.avilist.api.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.avilist.api.model.Bird;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class BirdRepository
{
    private final JdbcTemplate jdbc;

    public BirdRepository(JdbcTemplate jdbc)
    {
        this.jdbc = jdbc;
    }

    private final RowMapper<Bird> birdMapper = new RowMapper<Bird>()
    {
        @Override
        public Bird mapRow(ResultSet rs, int rowNum)
                throws SQLException
        {
            Bird bird = new Bird();

            bird.setBirdId(rs.getInt("bird_id"));
            bird.setScientificName(rs.getString("scientific_name"));
            bird.setCommonName(rs.getString("common_name"));
            bird.setAuthority(rs.getString("authority"));
            bird.setBirdRange(rs.getString("bird_range"));
            bird.setExtinctStatus(
                rs.getString("extinct_or_possibly_extinct")
            );
            bird.setGenusId(rs.getInt("genus_id"));

            int categoryId = rs.getInt("iucn_category_id");

            bird.setIucnCategoryId(
                rs.wasNull() ? null : categoryId
            );

            return bird;
        }
    };

    public List<Bird> findAll()
    {
        String sql = """
            SELECT *
            FROM Bird
            ORDER BY scientific_name
            LIMIT 100
            """;

        return jdbc.query(sql, birdMapper);
    }

    public Bird findById(int id)
    {
        String sql = """
            SELECT *
            FROM Bird
            WHERE bird_id = ?
            """;

        return jdbc.queryForObject(sql, birdMapper, id);
    }
}