package com.jeet.rest.responserecord.newsevents;

/**
 * Current movie details for a News Events lookup match. {@code movieId} and {@code title} are
 * required; the remaining values are nullable copies of the existing movie fields.
 */
public record NewsEventMovieDetails(
        String movieId,
        String title,
        String description,
        String thumbnailImage,
        String largeImage,
        String imdbUrl,
        String category) {
}
