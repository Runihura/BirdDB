package com.avilist.api.bird;

import java.net.URI;
import java.util.List;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/birds")
public class BirdController {

    // Repository handles SQL queries and database operations.
    private final BirdRepository repository;

    // Spring automatically provides the BirdRepository dependency.
    public BirdController(BirdRepository repository) {
        this.repository = repository;
    }

/* GET /api/birds
Retrieves a list of birds from the database.
Query parameter:
limit - Maximum number of birds to return (default: 100).
200 OK - Returns a JSON array of Bird objects.
Errors:
400 Bad Request - Limit is outside the range of 1-500.
 */
    @GetMapping
    public List<Bird> getBirds(
        @RequestParam(defaultValue = "100") int limit
    ) {
        // Prevent excessively large or invalid requests.
        if (limit < 1 || limit > 500) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Limit must be between 1 and 500"
            );
        }

        // Retrieve birds using the repository.
        return repository.findAll(limit);
    }

/* GET /api/birds/{id}
Retrieves a single bird using its database ID.
Path parameter:
id - Unique ID of the bird to retrieve.
200 OK - Returns a JSON object containing the bird's information.
Errors:
400 Bad Request - ID is less than 1.
404 Not Found - No bird exists with the provided ID.
 */
    @GetMapping("/{id}")
    public Bird getBirdById(@PathVariable int id) {

        // Prevent invalid bird IDs.
        if (id < 1) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid bird ID"
            );
        }

        // Search the database for the requested bird.
        Bird bird = repository.findById(id);

        // Return 404 if the requested bird does not exist.
        if (bird == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Bird not found"
            );
        }

        return bird;
    }

/* POST /api/birds
Creates a new bird in the database.
Request body:
Accepts a JSON object containing scientificName, commonName, authority,
birdRange, extinctOrPossiblyExtinct, genus, and iucnCategory.
201 Created - Returns the newly created Bird object and its resource location.
Errors:
400 Bad Request - Required fields are missing or the genus/IUCN category does not exist.
409 Conflict - A bird with the same scientific name already exists.
 */
    @PostMapping
    public ResponseEntity<Bird> createBird(
        @RequestBody CreateBirdRequest request
    ) {
        // Scientific name is required to identify each bird.
        if (request.scientificName() == null
                || request.scientificName().isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Scientific name is required"
            );
        }

        // Genus is required to connect the bird to its taxonomy.
        if (request.genus() == null || request.genus().isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Genus is required"
            );
        }

        try {
            // Insert the bird and retrieve its generated database ID.
            int newId = repository.create(request);

            // Retrieve the completed bird record, including taxonomy.
            Bird createdBird = repository.findById(newId);

            // Return 201 Created with the new resource location and bird data.
            return ResponseEntity
                .created(URI.create("/api/birds/" + newId))
                .body(createdBird);
        }
        catch (IllegalArgumentException e) {
            // Return 400 if the supplied genus or IUCN category is invalid.
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                e.getMessage()
            );
        }
        catch (DuplicateKeyException e) {
            // Return 409 if the scientific name is already in the database.
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A bird with that scientific name already exists"
            );
        }
    }
}
