package com.jeet.rest.responserecord.venue;

public record VenueScreeningItem(
        String movie,
        String movieId,
        String category,
        String large_picture,
        String ScreeningId,
        String venueId,
        String venue,
        String screeningDatesId,
        String date) {
}
