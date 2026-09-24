package com.jeet.rest.responserecord.movie;

public record MovieSummaryItem(
        String movieId,
        String name,
        String detail,
        String large_picture,
        String thumbnail_picture,
        String iMDB_url) {
}
