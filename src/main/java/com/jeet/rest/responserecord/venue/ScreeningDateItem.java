package com.jeet.rest.responserecord.venue;

public record ScreeningDateItem(
        int screeningDatesId,
        String screeningDate,
        int movieId,
        String venues_picture) {
}
