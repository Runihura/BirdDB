package com.avilist.api.bird;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import java.sql.PreparedStatement;
import java.sql.Statement;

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
    public int create(CreateBirdRequest request)
{
    // Find the genus ID.
    Integer genusId;

    try
    {
        genusId = jdbc.queryForObject(
            "SELECT genus_id FROM Genus WHERE genus_name = ?",
            Integer.class,
            request.genus()
        );
    }
    catch (EmptyResultDataAccessException e)
    {
        throw new IllegalArgumentException(
            "Genus does not exist: " + request.genus()
        );
    }

    // Find the IUCN category ID, if one was supplied.
    Integer categoryId = null;

    if (request.iucnCategory() != null
            && !request.iucnCategory().isBlank())
    {
        try
        {
            categoryId = jdbc.queryForObject(
                "SELECT iucn_category_id FROM IUCNCategory WHERE category_name = ?",
                Integer.class,
                request.iucnCategory()
            );
        }
        catch (EmptyResultDataAccessException e)
        {
            throw new IllegalArgumentException(
                "IUCN category does not exist: " + request.iucnCategory()
            );
        }
    }

    // Insert the bird and retrieve its generated ID.
    KeyHolder keyHolder = new GeneratedKeyHolder();

    final Integer finalCategoryId = categoryId;

    jdbc.update(connection ->
    {
        PreparedStatement statement = connection.prepareStatement(
            """
            INSERT INTO Bird (
                scientific_name,
                common_name,
                authority,
                bird_range,
                extinct_or_possibly_extinct,
                genus_id,
                iucn_category_id
            )
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """,
            Statement.RETURN_GENERATED_KEYS
        );

        statement.setString(1, request.scientificName());
        statement.setString(2, request.commonName());
        statement.setString(3, request.authority());
        statement.setString(4, request.birdRange());
        statement.setString(5, request.extinctOrPossiblyExtinct());
        statement.setInt(6, genusId);

        if (finalCategoryId == null)
        {
            statement.setNull(7, java.sql.Types.INTEGER);
        }
        else
        {
            statement.setInt(7, finalCategoryId);
        }

        return statement;
    }, keyHolder);

    return keyHolder.getKey().intValue();
}
}