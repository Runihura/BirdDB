package com.avilist.api.bird;

public record CreateBirdRequest(
    String scientificName,
    String commonName,
    String authority,
    String birdRange,
    String extinctOrPossiblyExtinct,
    String genus,
    String iucnCategory
) {}