package com.jeet.rest.responserecord.venue;

public record VenueItem(
        int venuesId,
        String name,
        String address,
        String contact,
        String venues_picture,
        String screen_screenId,
        int locationId) {
}
