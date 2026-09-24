package com.jeet.rest.responserecord.movie;

public record TrendingMovieItem(
        int movieId,
        String name,
        String thumbnail_picture,
        String large_picture,
        long bookedTickets,
        String lastBookingTime) {
}
