package com.jeet.rest.responserecord.movie;

import java.util.List;

public record SearchedMoviesResponse(List<MovieSummaryItem> searchedMovies) {
}
