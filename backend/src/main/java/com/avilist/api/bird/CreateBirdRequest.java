package com.avilist.api.bird;

/* Represents the JSON request body used to create a new bird.
Contains the information supplied by the client when sending
a POST request to /api/birds.
 */
public record CreateBirdRequest(
    String scientificName,
    String commonName,
    String authority,
    String birdRange,
    String extinctOrPossiblyExtinct,
    String genus,
    String iucnCategory
) {}
