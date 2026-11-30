package com.jeet.rest.responserecord.newsevents;

/**
 * One existing screening row matched by its {@code ScreeningDates} ID (serialized as a string).
 * {@code movieDetails} is null when the screen currently has no movie.
 */
public record NewsEventScreeningDetails(String screeningDateId, NewsEventMovieDetails movieDetails) {
}
