package com.jeet.rest.responserecord.venue;

public record LocationItem(
        int locationId,
        String formatted_address,
        String name,
        double latitude,
        double longitude,
        String thumbnail) {
}
