package com.avilist.api.bird;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class BirdRepository {

    private final JdbcTemplate jdbc;

    public BirdRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Get a list of birds
    public List<Bird> findAll(int limit) {

        String sql = """
            SELECT
                b.bird_id,
                b.scientific_name,
                b.common_name,
                b.authority,
                b.bird_range,
                b.extinct_or_possibly_extinct,
                g.genus_name,
                f.family_name,
                t.order_name,
                i.category_name
            FROM Bird b
            JOIN Genus g ON b.genus_id = g.genus_id
            JOIN Family f ON g.family_id = f.family_id
            JOIN TaxonomicOrder t ON f.order_id = t.order_id
            LEFT JOIN IUCNCategory i
                ON b.iucn_category_id = i.iucn_category_id
            ORDER BY b.scientific_name
            LIMIT ?
            """;

        return jdbc.query(sql, (rs, rowNum) ->
            new Bird(
                rs.getInt("bird_id"),
                rs.getString("scientific_name"),
                rs.getString("common_name"),
                rs.getString("authority"),
                rs.getString("bird_range"),
                rs.getString("extinct_or_possibly_extinct"),
                rs.getString("genus_name"),
                rs.getString("family_name"),
                rs.getString("order_name"),
                rs.getString("category_name")
            ),
            limit
        );
    }

    // Get one bird by its ID
    public Bird findById(int id) {

        String sql = """
            SELECT
                b.bird_id,
                b.scientific_name,
                b.common_name,
                b.authority,
                b.bird_range,
                b.extinct_or_possibly_extinct,
                g.genus_name,
                f.family_name,
                t.order_name,
                i.category_name
            FROM Bird b
            JOIN Genus g ON b.genus_id = g.genus_id
            JOIN Family f ON g.family_id = f.family_id
            JOIN TaxonomicOrder t ON f.order_id = t.order_id
            LEFT JOIN IUCNCategory i
                ON b.iucn_category_id = i.iucn_category_id
            WHERE b.bird_id = ?
            """;

        List<Bird> results = jdbc.query(sql, (rs, rowNum) ->
            new Bird(
                rs.getInt("bird_id"),
                rs.getString("scientific_name"),
                rs.getString("common_name"),
                rs.getString("authority"),
                rs.getString("bird_range"),
                rs.getString("extinct_or_possibly_extinct"),
                rs.getString("genus_name"),
                rs.getString("family_name"),
                rs.getString("order_name"),
                rs.getString("category_name")
            ),
            id
        );

        return results.isEmpty() ? null : results.get(0);
    }
}
