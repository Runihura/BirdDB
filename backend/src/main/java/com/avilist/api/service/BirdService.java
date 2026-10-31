package com.avilist.api.service;

import java.util.List;

import com.avilist.api.model.Bird;
import com.avilist.api.repository.BirdRepository;

import org.springframework.stereotype.Service;

@Service
public class BirdService
{
    private final BirdRepository repository;

    public BirdService(BirdRepository repository)
    {
        this.repository = repository;
    }

    public List<Bird> getAllBirds()
    {
        return repository.findAll();
    }

    public Bird getBirdById(int id)
    {
        return repository.findById(id);
    }
}