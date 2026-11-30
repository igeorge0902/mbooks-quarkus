package com.jeet.rest;

import com.jeet.api.Movie;
import com.jeet.rest.requestbean.NewsEventLookupRequest;
import com.jeet.rest.responserecord.movie.MovieVenueResponse;
import com.jeet.rest.responserecord.movie.SearchedMoviesResponse;
import com.jeet.rest.requestbean.FullTextMovieSearchParams;
import com.jeet.rest.requestbean.MoviePagingParams;
import com.jeet.rest.requestbean.MovieSearchParams;
import com.jeet.rest.requestbean.TrendingMoviesParams;
import com.jeet.service.MovieService;
import com.jeet.utils.AesUtil;
import com.jeet.utils.CustomExceptions;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@Path("/rest")
@RequestScoped
public class MovieController {
    private static final String SALT = "3FF2EC019C627B945225DEBAD71A01B6985FE84C95A70EB132882F88C0A59A55";
    private static final String IV = "F27D5C9927726BCEFE7510B1BDD3D137";
    private static final String APIKEY = "19891213";
    private static final AesUtil AES = new AesUtil(128, 1000);
    private static final Logger LOG = Logger.getLogger(MovieController.class.getName());

    @Inject MovieService movieService;
    @Inject ApiResponseFactory responses;

    @GET
    @Path("/book/hello")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGreeting() {
        return responses.ok(Map.of("greeting", "hello"));
    }

    @GET
    @Path("/book/trending-movies")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getTrendingMovies(@BeanParam TrendingMoviesParams params) {
        if (params.days < 1) {
            return responses.error(
                    Response.Status.BAD_REQUEST,
                    Map.of("error", "INVALID_PARAM", "message", "Parameter 'days' must be >= 1."));
        }
        if (params.limit < 1 || params.limit > 50) {
            return responses.error(
                    Response.Status.BAD_REQUEST,
                    Map.of("error", "INVALID_PARAM", "message", "Parameter 'limit' must be between 1 and 50."));
        }
        try {
            var result = movieService.trendingMovies(params.days, params.limit);
            LOG.info("trending-movies: days=" + params.days + " limit=" + params.limit
                    + " resultSize=" + result.trendingMovies().size());
            return responses.ok(result);
        } catch (Exception exception) {
            return responses.error(
                    Response.Status.INTERNAL_SERVER_ERROR,
                    Map.of("error", "INTERNAL_ERROR", "message", "An unexpected error occurred."));
        }
    }

    @GET
    @Path("/book/movies/{name}/{order}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response searchMovies(@BeanParam MovieSearchParams params) {
        SearchedMoviesResponse result = movieService.search(params.name, params.order);
        if (result == null) {
            throw new CustomExceptions("Error!", "Wrong sorting argument");
        }
        if (result.searchedMovies().isEmpty()) {
            throw new CustomExceptions("Error!", "No results for the search.");
        }
        return responses.ok(result);
    }

    @GET
    @Path("/book/movies/search")
    @Produces(MediaType.APPLICATION_JSON)
    public Response fullTextSearchMovies(@BeanParam FullTextMovieSearchParams params) {
        if (params.match.length() < 3) {
            throw new CustomExceptions("Error!", "Search query has to be at least 3 characters long.");
        }
        SearchedMoviesResponse result =
                movieService.fullTextSearch(params.match, params.category, params.setFirstResult);
        if (result.searchedMovies().isEmpty()) {
            return responses.ok(Map.of("NotFoundMovies", List.of("No such movie(s)")));
        }
        return responses.ok(result);
    }

    @GET
    @Path("/book/movies")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllMovies() {
        List<Movie> movies = movieService.getAllMovies(-1, "");
        if (movies.isEmpty()) {
            return responses.okLastModified(Map.of("NotFoundMovies", "EndOfFile:)"));
        }
        return responses.okLastModified(movieService.movieList(movies));
    }

    @GET
    @Path("/book/movies/paging")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllMoviesWithPaging(@BeanParam MoviePagingParams params) {
        String apiKey = AES.encrypt(SALT, IV, APIKEY, params.device);
        NewCookie cookie = new NewCookie(
                "ApiKey",
                apiKey.trim(),
                params.request.getContextPath(),
                null,
                null,
                1800,
                true);
        List<Movie> movies = movieService.getAllMovies(params.setFirstResult, params.category);
        if (movies.isEmpty()) {
            return responses.okPaged(Map.of("NotFoundMovies", "EndOfFile:)"), apiKey, cookie);
        }
        return responses.okPaged(movieService.movieList(movies), apiKey, cookie);
    }

    @GET
    @Path("/book/venue/movies")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMoviesForVenue(@QueryParam("locationId") int locationId) {
        MovieVenueResponse result = movieService.getMoviesForVenue(locationId);
        if (result.movies() == null || result.venue() == null) {
            throw new CustomExceptions("Error!", "No movies or venue available.");
        }
        return responses.okLastModified(result);
    }

    /** Internal News Events lookup used only by mbook; the body is not validated beyond JSON binding. */
    @POST
    @Path("/book/news-events-lookup")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response findMoviesForScreeningDates(NewsEventLookupRequest request) {
        return responses.ok(movieService.findMoviesForScreeningDates(request));
    }
}
