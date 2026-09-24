package com.jeet.rest.responserecord.movie;

import com.jeet.rest.responserecord.venue.VenueItem;

import java.util.List;

public record MovieVenueResponse(List<MovieSummaryItem> movies, List<VenueItem> venue) {
}
