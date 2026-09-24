package com.jeet.rest.responserecord.venue;

public record ScreenCreatedResponse(
        String movie,
        String date,
        String venue,
        String ScreeningId,
        String ScreeningDateId) {
}
