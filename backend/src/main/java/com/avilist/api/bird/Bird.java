package com.avilist.api.bird;

/* Represents a bird record returned by the API.
Each Bird object contains information retrieved from the database,
including its scientific classification and conservation status.
 */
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
