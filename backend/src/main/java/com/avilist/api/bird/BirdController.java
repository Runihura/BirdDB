package com.avilist.api.bird;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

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
}