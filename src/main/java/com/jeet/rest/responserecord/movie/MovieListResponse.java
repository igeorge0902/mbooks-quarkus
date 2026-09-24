package com.jeet.rest.responserecord.movie;

import java.util.List;

public record MovieListResponse(List<MovieSummaryItem> movies) {
}
