package com.jeet.rest.responserecord.newsevents;

import java.util.List;

/** Response of the internal {@code POST /rest/book/news-events-lookup}. Missing screens are omitted. */
public record NewsEventLookupResponse(List<NewsEventScreeningDetails> screeningMatches) {
}
