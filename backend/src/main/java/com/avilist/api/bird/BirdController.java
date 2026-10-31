package com.avilist.api.bird;

import java.net.URI;
import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/birds")
public class BirdController {

    private final BirdRepository repository;

    public BirdController(BirdRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Bird> getBirds(
        @RequestParam(defaultValue = "100") int limit
    ) {
        if (limit < 1 || limit > 500) {
            throw new IllegalArgumentException(
                "Limit must be between 1 and 500"
            );
        }

        return repository.findAll(limit);
    }
    @GetMapping("/{id}")
public Bird getBirdById(@PathVariable int id) {

    if (id < 1) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Invalid bird ID"
        );
    }

    Bird bird = repository.findById(id);

    if (bird == null) {
        throw new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Bird not found"
        );
    }

    return bird;
}
@PostMapping
public ResponseEntity<Bird> createBird(
        @RequestBody CreateBirdRequest request)
{
    if (request.scientificName() == null
            || request.scientificName().isBlank())
    {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Scientific name is required"
        );
    }

    if (request.genus() == null || request.genus().isBlank())
    {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Genus is required"
        );
    }

    try
    {
        int newId = repository.create(request);
        Bird createdBird = repository.findById(newId);

        return ResponseEntity
            .created(URI.create("/api/birds/" + newId))
            .body(createdBird);
    }
    catch (IllegalArgumentException e)
    {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            e.getMessage()
        );
    }
    catch (DuplicateKeyException e)
    {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "A bird with that scientific name already exists"
        );
    }
}
}