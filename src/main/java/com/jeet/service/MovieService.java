package com.jeet.service;

import com.jeet.api.*;
import com.jeet.db.DAO;
import com.jeet.db.Enums;
import com.jeet.rest.responsemapper.MovieMapper;
import com.jeet.rest.responsemapper.VenueMapper;
import com.jeet.rest.requestbean.NewsEventLookupRequest;
import com.jeet.rest.responserecord.movie.MovieListResponse;
import com.jeet.rest.responserecord.movie.MovieVenueResponse;
import com.jeet.rest.responserecord.movie.SearchedMoviesResponse;
import com.jeet.rest.responserecord.movie.TrendingMoviesResponse;
import com.jeet.rest.responserecord.newsevents.NewsEventLookupResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

@ApplicationScoped
public class MovieService {
    @Inject DAO dao;
    @Inject MovieMapper mapper;
    @Inject VenueMapper venueMapper;

    public List<Movie> getAllMovies(int offset, String category) {
        return dao.getAllMovies(offset, category);
    }

    public MovieListResponse movieList(List<Movie> movies) {
        return mapper.toMovieList(movies);
    }

    public SearchedMoviesResponse search(String name, String order) {
        if (!order.equalsIgnoreCase(Enums.SortOrder.ASC.get())
                && !order.equalsIgnoreCase(Enums.SortOrder.DESC.get())) {
            return null;
        }
        return mapper.toSearchResults(dao.searchMovies(name, order));
    }

    public SearchedMoviesResponse fullTextSearch(String match, String category, int offset) {
        return mapper.toSearchResults(dao.fullTextSearchMovies(match, category, offset));
    }

    public MovieVenueResponse getMoviesForVenue(int locationId) {
        List<Movie> movies = dao.getMoviesForVenue(locationId);
        List<Venues> venues = copyVenues(dao.getVenueByLocation(locationId));
        return new MovieVenueResponse(mapper.toItems(movies), venueMapper.toVenues(venues));
    }

    public TrendingMoviesResponse trendingMovies(int days, int limit) {
        return mapper.toTrendingMovies(dao.getTrendingMovies(days, limit));
    }

    /**
     * News Events lookup: resolves the current movie for each existing screening row. Internal
     * endpoint: mbook sends IDs taken from its own stored events, so the request is not
     * validated and garbage fails loudly as a 500, which the caller maps to 502.
     */
    public NewsEventLookupResponse findMoviesForScreeningDates(NewsEventLookupRequest request) {
        List<Integer> ids = request.screeningDateIds().stream().map(Integer::valueOf).toList();
        return new NewsEventLookupResponse(dao.findMoviesForScreeningDates(ids));
    }

    private List<Venues> copyVenues(List<Venues> source) {
        return source.stream().map(venue -> {
            Venues copy = new Venues();
            copy.setVenuesId(venue.getVenuesId());
            copy.setName(venue.getName());
            copy.setAddress(venue.getAddress());
            copy.setContact(venue.getContact());
            copy.setVenues_picture(venue.getVenues_picture());
            copy.setScreen_screenId(venue.getScreen_screenId());
            return copy;
        }).toList();
    }
}
