package com.jeet.rest.responserecord.movie;

import java.util.List;

public record TrendingMoviesResponse(List<TrendingMovieItem> trendingMovies) {
}
