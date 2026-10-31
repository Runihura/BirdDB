package com.avilist.api.bird;

import org.springframework.web.bind.annotation.*;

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
}