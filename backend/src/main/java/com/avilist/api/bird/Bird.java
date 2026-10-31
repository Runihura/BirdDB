package com.avilist.api.bird;

public record Bird(
    int birdId,
    String scientificName,
    String commonName,
    String authority,
    String birdRange,
    String extinctOrPossiblyExtinct,
    String genus,
    String family,
    String taxonomicOrder,
    String iucnCategory
) {
}