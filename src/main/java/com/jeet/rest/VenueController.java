package com.jeet.rest;

import com.jeet.api.*;
import com.jeet.broadcasting.KafkaMessageProducer;
import com.jeet.broadcasting.eventModel.AddMovie;
import com.jeet.broadcasting.serialization.Serialization;
import com.jeet.rest.requestbean.ScreeningDatesParams;
import com.jeet.rest.responserecord.venue.DeleteScreenResponse;
import com.jeet.rest.responserecord.venue.LocationItem;
import com.jeet.rest.responserecord.venue.LocationsResponse;
import com.jeet.rest.responserecord.venue.ScreenCreatedResponse;
import com.jeet.rest.responserecord.venue.ScreenResponse;
import com.jeet.rest.responserecord.venue.ScreeningDatesResponse;
import com.jeet.rest.responserecord.venue.SeatsResponse;
import com.jeet.rest.responserecord.venue.VenueScreeningsResponse;
import com.jeet.rest.responserecord.venue.VenuesResponse;
import com.jeet.service.VenueService;
import com.jeet.utils.CustomExceptions;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.json.JSONObject;

import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Path("/rest")
@RequestScoped
public class VenueController {
    @Inject VenueService venueService;
    @Inject ApiResponseFactory responses;

    @GET
    @Path("/book/venue/{movieId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getVenuesForMovie(@PathParam("movieId") int movieId) {
        VenuesResponse result = venueService.getVenuesForMovie(movieId);
        if (result == null) {
            throw new CustomExceptions("Error!", "No venues available.");
        }
        return responses.okLastModified(result);
    }

    @GET
    @Path("/book/venue/v2/{movieId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getLocationForMovie(@PathParam("movieId") int movieId) {
        LocationsResponse result = venueService.getLocationsForMovie(movieId);
        if (result.locations().isEmpty()) {
            throw new CustomExceptions("Error!", "No locations available.");
        }
        return responses.okLastModified(result);
    }

    @GET
    @Path("/book/locations/venue")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getLocationForVenue(@QueryParam("venuesId") int venuesId) {
        LocationItem result = venueService.getLocationForVenue(venuesId);
        if (result == null) {
            throw new CustomExceptions("Error!", "There is no location or venue data available.");
        }
        return responses.okLastModified(result);
    }

    @GET
    @Path("book/locations")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllLocation() {
        LocationsResponse result = venueService.getAllLocations();
        if (result == null) {
            throw new CustomExceptions("Error", "No locations available.");
        }
        return responses.okLastModified(result);
    }

    @GET
    @Path("/book/admin/moviesonvenues")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllMoviesOnAllVenues() {
        VenueScreeningsResponse result = venueService.getAllScreenings();
        if (result == null) {
            throw new CustomExceptions("Error", "No locations available.");
        }
        if (result.venues().isEmpty()) {
            return responses.okLastModified(java.util.Map.of());
        }
        return responses.okLastModified(result);
    }

    @GET
    @Path("/book/admin/moviesonvenuescategorized")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllMoviesOnAllVenuesWithCategory(@QueryParam("category") String category) {
        VenueScreeningsResponse result = venueService.getScreeningsByCategory(category);
        if (result == null) {
            throw new CustomExceptions("Error", "No locations available.");
        }
        if (result.venues().isEmpty()) {
            return responses.okLastModified(java.util.Map.of());
        }
        return responses.okLastModified(result);
    }

    @GET
    @Path("/book/admin/moviesonvenuessearch")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllMoviesOnAllVenuesForSearch(@QueryParam("match") String match) {
        VenueScreeningsResponse result = venueService.searchScreenings(match);
        if (result == null) {
            throw new CustomExceptions("Error", "No locations available.");
        }
        if (result.venues().isEmpty()) {
            return responses.okLastModified(java.util.Map.of());
        }
        return responses.okLastModified(result);
    }

    @GET
    @Path("/book/dates/{locationId}/{movieId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getDatesForMovieOnVenue(@BeanParam ScreeningDatesParams params) {
        ScreeningDatesResponse result = venueService.getDates(params.locationId, params.movieId);
        if (result == null) {
            throw new CustomExceptions("Error!", "No screening dates available for the movie");
        }
        return responses.okLastModified(result);
    }

    @GET
    @Path("/book/seats/{screeningDateId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSeatsForScreenForMovieOnVenue(@PathParam("screeningDateId") int screeningDateId) {
        SeatsResponse result = venueService.getSeats(screeningDateId);
        if (result == null) {
            throw new CustomExceptions("Error!", "No seats available for the screening.");
        }
        return responses.okLastModified(result);
    }

    @POST
    @Path("/book/admin/addscreen")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addScreen(String body) throws ParseException, IOException {
        JSONObject input = new JSONObject(body);
        String movie = input.getString("movie");
        String date = input.getString("date");
        String venue = input.getString("venue");
        String screeningId = input.getString("ScreeningId");
        Screen created = venueService.addScreen(
                movie,
                date,
                venue,
                Integer.parseInt(input.getString("nrOfRows")),
                Integer.parseInt(input.getString("nrOfSeatsInRow")),
                screeningId,
                input.getString("category"));
        String actualScreeningId = created.getScreenId();
        if (actualScreeningId.contains("Error:")) {
            return responses.error(
                    Response.Status.CONFLICT,
                    new ScreenResponse(movie, date, venue, actualScreeningId));
        }

        String screeningDateId = Integer.toString(created.getScreeningDates().getScreeningDatesId());
        publishAddedMovie(movie, date, venue, actualScreeningId, screeningDateId, "created");
        return responses.ok(new ScreenCreatedResponse(
                movie,
                date,
                venue,
                actualScreeningId,
                screeningDateId));
    }

    @POST
    @Path("/book/admin/updatescreen")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateScreen(String body) throws ParseException, IOException {
        JSONObject input = new JSONObject(body);
        String movieId = input.getString("movieId");
        String date = input.getString("date");
        String venue = input.getString("venue");
        Screen updated = venueService.updateScreen(
                venue,
                Integer.parseInt(input.getString("venueId")),
                Integer.parseInt(input.getString("ScreeningDatesId")),
                Integer.parseInt(movieId),
                input.getString("screenId"),
                date,
                input.getString("category"));
        ScreenResponse response = new ScreenResponse(movieId, date, venue, updated.getScreenId());
        if (updated.getScreenId().contains("Error:")) {
            return responses.error(Response.Status.CONFLICT, response);
        }
        publishAddedMovie(updated.getMovie().getName(), date, venue, updated.getScreenId(),
                Integer.toString(updated.getScreeningDates().getScreeningDatesId()), "updated");
        return responses.ok(response);
    }

    @DELETE
    @Path("/book/admin/deletescreen")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response deleteScreen(String body) throws ParseException, IOException {
        String screeningDateId = new JSONObject(body).getString("ScreeningDatesId");
        DeleteScreenResponse response = new DeleteScreenResponse(screeningDateId);
        AddMovie snapshot = venueService.getScreenNewsSnapshot(Integer.parseInt(screeningDateId));
        if (snapshot == null) {
            return responses.error(Response.Status.CONFLICT, response);
        }
        if (!venueService.deleteScreen(Integer.parseInt(screeningDateId))) {
            return responses.error(Response.Status.CONFLICT, response);
        }
        publishAddedMovie(snapshot.movie, snapshot.date, snapshot.venue,
                snapshot.screeningId, snapshot.screeningDatesId, "deleted");
        return responses.ok(response);
    }

    private void publishAddedMovie(
            String movie,
            String date,
            String venue,
            String screeningId,
            String screeningDateId,
            String eventType) throws IOException {
        AddMovie event = new AddMovie();
        event.movie = movie;
        event.date = date;
        event.venue = venue;
        event.screeningId = screeningId;
        event.screeningDatesId = screeningDateId;
        event.eventType = eventType;
        event.createdAt = LocalDateTime.now(ZoneOffset.UTC);

        String message = new Serialization().serializeAddMovie(event);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> new KafkaMessageProducer().sendMessage(message));
        executor.shutdown();
    }
}
