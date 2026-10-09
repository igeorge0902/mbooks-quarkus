package com.jeet.service;

import com.jeet.api.*;
import com.jeet.broadcasting.eventModel.AddMovie;
import com.jeet.db.DAO;
import com.jeet.rest.responsemapper.VenueMapper;
import com.jeet.rest.responserecord.venue.LocationItem;
import com.jeet.rest.responserecord.venue.LocationsResponse;
import com.jeet.rest.responserecord.venue.ScreeningDatesResponse;
import com.jeet.rest.responserecord.venue.SeatsResponse;
import com.jeet.rest.responserecord.venue.VenueScreeningsResponse;
import com.jeet.rest.responserecord.venue.VenuesResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.text.ParseException;
import java.util.List;

@ApplicationScoped
public class VenueService {
    @Inject DAO dao;
    @Inject VenueMapper mapper;

    public VenuesResponse getVenuesForMovie(int movieId) {
        List<Venues> venues = dao.getVenuesForMovie(movieId).stream().map(venue -> {
            Venues copy = new Venues();
            copy.setVenuesId(venue.getVenuesId());
            copy.setName(venue.getName());
            copy.setAddress(venue.getAddress());
            copy.setContact(venue.getContact());
            copy.setVenues_picture(venue.getVenues_picture());
            copy.setScreen_screenId(venue.getScreen_screenId());
            copy.setLocationId(venue.getLocation().getLocationId());
            return copy;
        }).toList();
        return new VenuesResponse(mapper.toVenues(venues));
    }

    public LocationsResponse getLocationsForMovie(int movieId) {
        return new LocationsResponse(mapper.toLocations(dao.getLocationForMovie(movieId)));
    }

    public LocationItem getLocationForVenue(int venueId) {
        Venues venue = dao.getLocationForVenue(venueId);
        return venue == null ? null : mapper.toLocation(venue.getLocation());
    }

    public LocationsResponse getAllLocations() {
        return new LocationsResponse(mapper.toLocations(dao.getAllLocations()));
    }

    public VenueScreeningsResponse getAllScreenings() {
        return new VenueScreeningsResponse(mapper.toScreenings(dao.getAllVenuesForUpdate()));
    }

    public VenueScreeningsResponse getScreeningsByCategory(String category) {
        return new VenueScreeningsResponse(mapper.toScreenings(dao.getAllVenuesForUpdate()).stream()
                .filter(item -> item.category().equalsIgnoreCase(category)).toList());
    }

    public VenueScreeningsResponse searchScreenings(String match) {
        String normalized = match.toLowerCase();
        return new VenueScreeningsResponse(mapper.toScreenings(dao.getAllVenuesForUpdate()).stream()
                .filter(item -> item.movie().toLowerCase().contains(normalized)).toList());
    }

    public ScreeningDatesResponse getDates(int locationId, int movieId) {
        return new ScreeningDatesResponse(mapper.toDates(
                dao.getScreeningDatesForMovieOnVenue(locationId, movieId)));
    }

    public SeatsResponse getSeats(int screeningDateId) {
        return new SeatsResponse(mapper.toSeats(dao.getSeatsForScreening(screeningDateId)));
    }

    public Screen addScreen(
            String movie,
            String date,
            String venue,
            int rows,
            int seatsPerRow,
            String screeningId,
            String category) throws ParseException {
        return dao.insertNewScreen(movie, date, venue, rows, seatsPerRow, screeningId, category);
    }

    public Screen updateScreen(
            String venue,
            int venueId,
            int screeningDateId,
            int movieId,
            String screenId,
            String date,
            String category) throws ParseException {
        return dao.updateScreen(venue, venueId, screeningDateId, movieId, screenId, date, category);
    }

    public boolean deleteScreen(int screeningDateId) {
        return dao.deleteScreen(screeningDateId);
    }

    public AddMovie getScreenNewsSnapshot(int screeningDateId) {
        return dao.getScreenNewsSnapshot(screeningDateId);
    }
}
