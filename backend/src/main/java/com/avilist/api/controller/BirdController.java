package com.avilist.api.controller;

import java.util.List;

import com.avilist.api.model.Bird;
import com.avilist.api.service.BirdService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/birds")
public class BirdController
{
    private final BirdService service;

    public BirdController(BirdService service)
    {
        this.service = service;
    }

    @GetMapping
    public List<Bird> getAllBirds()
    {
        return service.getAllBirds();
    }

    @GetMapping("/{id}")
    public Bird getBirdById(@PathVariable int id)
    {
        return service.getBirdById(id);
    }
}