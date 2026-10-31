package com.avilist.api.bird;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class BirdRepository {

    // JdbcTemplate handles SQL queries and database operations.
    private final JdbcTemplate jdbc;

    // Spring automatically provides the JdbcTemplate dependency.
    public BirdRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

/* findAll(int limit)
Retrieves a list of birds from the database.
Parameter:
limit - Maximum number of bird records to retrieve.
Returns:
List<Bird> - A list of Bird objects containing bird information and taxonomy.
SQL operations:
JOIN - Connects Bird, Genus, Family, and TaxonomicOrder tables.
LEFT JOIN - Includes IUCN category information when available.
ORDER BY - Sorts results alphabetically by scientific name.
LIMIT - Restricts the number of returned records.
 */
    public List<Bird> findAll(int limit) {

        // SQL query retrieves bird information and its related taxonomy.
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

        // Execute the query and convert each database row into a Bird object.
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

/* findById(int id)
Retrieves one bird using its unique database ID.
Parameter:
id - ID of the bird to retrieve.
Returns:
Bird - Bird object containing the requested bird's information.
null - Returned when no bird exists with the provided ID.
SQL operations:
JOIN - Connects the bird to its genus, family, and taxonomic order.
LEFT JOIN - Retrieves IUCN category information when available.
WHERE - Filters results using the supplied bird ID.
 */
    public Bird findById(int id) {

        // SQL query retrieves one bird and its related taxonomy.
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

        // Execute the query and convert the matching row into a Bird object.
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

        // Return null if no matching bird was found.
        return results.isEmpty() ? null : results.get(0);
    }

/* create(CreateBirdRequest request)
Creates a new bird record in the database.
Parameter:
request - Contains the bird information supplied by the API client.
Returns:
int - Database ID generated for the newly created bird.
Errors:
IllegalArgumentException - Genus or IUCN category does not exist.
DuplicateKeyException - Scientific name already exists in the database.
SQL operations:
SELECT - Retrieves the genus and optional IUCN category IDs.
INSERT - Adds the new bird record to the Bird table.
 */
    public int create(CreateBirdRequest request)
    {
        // Find the database ID associated with the supplied genus.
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
            // Reject the request if the supplied genus does not exist.
            throw new IllegalArgumentException(
                "Genus does not exist: " + request.genus()
            );
        }

        // Find the IUCN category ID if a category was supplied.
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
                // Reject the request if the supplied category does not exist.
                throw new IllegalArgumentException(
                    "IUCN category does not exist: " + request.iucnCategory()
                );
            }
        }

        // Prepare a holder to capture the ID generated by the database.
        KeyHolder keyHolder = new GeneratedKeyHolder();

        // Create a final reference so the category ID can be used in the SQL lambda.
        final Integer finalCategoryId = categoryId;

        // Insert the new bird record and request its generated database ID.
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

            // Assign request values to the corresponding SQL parameters.
            statement.setString(1, request.scientificName());
            statement.setString(2, request.commonName());
            statement.setString(3, request.authority());
            statement.setString(4, request.birdRange());
            statement.setString(5, request.extinctOrPossiblyExtinct());
            statement.setInt(6, genusId);

            // Store NULL when no IUCN category was provided.
            if (finalCategoryId == null)
            {
                statement.setNull(7, java.sql.Types.INTEGER);
            }
            else
            {
                // Otherwise, assign the matching IUCN category ID.
                statement.setInt(7, finalCategoryId);
            }

            return statement;
        }, keyHolder);

        // Return the ID generated for the newly inserted bird.
        return keyHolder.getKey().intValue();
    }
}
