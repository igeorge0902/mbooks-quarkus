# Trending Movies Refactor Draft

## Purpose

Refactor the trending-movies endpoint so the controller stays thin and the response shape is handled in a dedicated mapper.

The recommended structure is:

- keep the mapper as a separate `public class`
- keep the response models as separate top-level `record` types
- avoid building JSON directly in the controller

## Recommendation

**No, the response records should not be part of `public class TrendingMoviesMapper`.**

It is clearer to keep them as separate top-level types:

- `TrendingMoviesMapper` → mapping logic only
- `TrendingMoviesResponse` → wrapper response record
- `TrendingMovieItem` → item response record

You *can* nest records inside a class in Java, but for this case it is usually cleaner to keep them separate.

## Where to store the files

For this project, the cleanest layout is:

```text
src/main/java/com/jeet/api/TrendingMoviesResponse.java
src/main/java/com/jeet/api/TrendingMovieItem.java
src/main/java/com/jeet/rest/TrendingMoviesMapper.java
```

If you prefer a more explicit package for mapping, you can also use:

```text
src/main/java/com/jeet/mapper/TrendingMoviesMapper.java
```

The key idea is:

- put the response records in `com.jeet.api`
- put the mapper in its own class file
- keep the controller separate from both

## Why separate top-level records are better

- the API contract is easier to read
- the mapper is only responsible for conversion
- the response types can be reused and tested independently
- the controller stays focused on HTTP concerns

## Target flow

1. Client calls `GET /book/trending-movies`
2. Controller reads `days` and `limit`
3. Controller calls `bookingHandler.getTrendingMovies(days, limit)`
4. Mapper converts the internal rows into response records
5. Controller returns `TrendingMoviesResponse`

## Example mapper

The mapper stays separate from the records and transforms the internal result into API output.

```java
@ApplicationScoped
public class TrendingMoviesMapper {

    public TrendingMoviesResponse toResponse(List<TrendingMovieRow> rows) {
        List<TrendingMovieItem> items = rows.stream()
            .map(this::toItem)
            .toList();

        return new TrendingMoviesResponse(items);
    }

    private TrendingMovieItem toItem(TrendingMovieRow row) {
        return new TrendingMovieItem(
            row.getMovieId(),
            row.getName(),
            row.getThumbnail_picture(),
            row.getLarge_picture(),
            row.getBookedTickets(),
            row.getLastBookingTime()
        );
    }
}
```

## Example response records

These are the API-facing types and should remain separate top-level records.

```java
public record TrendingMoviesResponse(List<TrendingMovieItem> trendingMovies) {}

public record TrendingMovieItem(
    int movieId,
    String name,
    String thumbnail_picture,
    String large_picture,
    long bookedTickets,
    Instant lastBookingTime
) {}
```

## Example controller

The controller only orchestrates the request and delegates mapping to `TrendingMoviesMapper`.

```java
@Inject TrendingMoviesMapper trendingMoviesMapper;

@GET
@Path("/book/trending-movies")
@Produces(MediaType.APPLICATION_JSON)
public TrendingMoviesResponse getTrendingMovies(
        @QueryParam("days") @DefaultValue("30") int days,
        @QueryParam("limit") @DefaultValue("10") int limit) {

    return trendingMoviesMapper.toResponse(
        bookingHandler.getTrendingMovies(days, limit)
    );
}
```

## Notes

- If `TrendingMovieRow` is kept, it remains an internal projection type, not the API response type.
- If the service returns raw rows instead, the mapper can be adjusted without changing the controller contract.
- If the timestamp arrives as a string, the mapper should convert it to `Instant`.

## Summary

The cleanest version of this refactor is:

- **controller** → handles HTTP only
- **mapper** → converts internal data into response records
- **response records** → top-level API model types
- **TrendingMovieRow** → optional internal projection, not required by the response layer

