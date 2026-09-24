package com.jeet.rest.responsemapper;

import com.jeet.api.*;
import com.jeet.rest.responserecord.movie.MovieListResponse;
import com.jeet.rest.responserecord.movie.MovieSummaryItem;
import com.jeet.rest.responserecord.movie.SearchedMoviesResponse;
import com.jeet.rest.responserecord.movie.TrendingMovieItem;
import com.jeet.rest.responserecord.movie.TrendingMoviesResponse;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class MovieMapper {

    public List<MovieSummaryItem> toItems(List<Movie> movies) {
        return movies.stream().map(this::toItem).toList();
    }

    public MovieListResponse toMovieList(List<Movie> movies) {
        return new MovieListResponse(toItems(movies));
    }

    public SearchedMoviesResponse toSearchResults(List<Movie> movies) {
        return new SearchedMoviesResponse(toItems(movies));
    }

    public TrendingMoviesResponse toTrendingMovies(List<TrendingMovieRow> rows) {
        return new TrendingMoviesResponse(rows.stream()
                                              .map(row -> new TrendingMovieItem(
                        row.getMovieId(),
                        row.getName(),
                        row.getThumbnail_picture() == null ? "" : row.getThumbnail_picture(),
                        row.getLarge_picture() == null ? "" : row.getLarge_picture(),
                        row.getBookedTickets(),
                        row.getLastBookingTime()))
                                              .toList());
    }

    private MovieSummaryItem toItem(Movie movie) {
        return new MovieSummaryItem(
                String.valueOf(movie.getMovieId()),
                movie.getName(),
                movie.getDetail(),
                movie.getLarge_picture(),
                movie.getThumbnail_picture(),
                movie.getiMDB_url());
    }
}
