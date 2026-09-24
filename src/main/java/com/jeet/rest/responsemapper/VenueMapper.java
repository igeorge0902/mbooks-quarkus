package com.jeet.rest.responsemapper;

import com.jeet.api.*;
import com.jeet.rest.responserecord.venue.LocationItem;
import com.jeet.rest.responserecord.venue.ScreeningDateItem;
import com.jeet.rest.responserecord.venue.SeatItem;
import com.jeet.rest.responserecord.venue.VenueItem;
import com.jeet.rest.responserecord.venue.VenueScreeningItem;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class VenueMapper {

    public List<VenueItem> toVenues(List<Venues> venues) {
        return venues.stream().map(venue -> new VenueItem(
                venue.getVenuesId(),
                venue.getName(),
                venue.getAddress(),
                venue.getContact(),
                venue.getVenues_picture(),
                venue.getScreen_screenId(),
                venue.getLocationId())).toList();
    }

    public List<LocationItem> toLocations(List<Location> locations) {
        return locations.stream().map(location -> new LocationItem(
                location.getLocationId(),
                location.getFormatted_address(),
                location.getName(),
                location.getLatitude(),
                location.getLongitude(),
                location.getThumbnail())).toList();
    }

    public LocationItem toLocation(Location location) {
        return toLocations(List.of(location)).get(0);
    }

    public List<VenueScreeningItem> toScreenings(List<Venues> venues) {
        return venues.stream().map(venue -> new VenueScreeningItem(
                venue.getScreen().getMovie().getName(),
                String.valueOf(venue.getScreen().getMovie().getMovieId()),
                venue.getScreen().getMovie().getCategory(),
                venue.getScreen().getMovie().getLarge_picture(),
                venue.getScreen_screenId(),
                String.valueOf(venue.getVenuesId()),
                venue.getName(),
                String.valueOf(venue.getScreen().getScreeningDates().getScreeningDatesId()),
                String.valueOf(venue.getScreen().getScreeningDates().getScreeningDate())))
                .toList();
    }

    public List<ScreeningDateItem> toDates(List<ScreeningDates> dates) {
        return dates.stream().map(date -> new ScreeningDateItem(
                date.getScreeningDatesId(),
                String.valueOf(date.getScreeningDate()),
                date.getMovieId(),
                date.getVenues_picture())).toList();
    }

    public List<SeatItem> toSeats(List<Seats> seats) {
        return seats.stream().map(seat -> new SeatItem(
                seat.getSeatId(),
                seat.getSeatNumber(),
                seat.getSeatRow(),
                seat.getIsReserved(),
                seat.getPrice(),
                seat.getTax())).toList();
    }
}
