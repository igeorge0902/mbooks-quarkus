package com.jeet.rest.requestbean;

import java.util.List;

/**
 * Body of the internal {@code POST /rest/book/news-events-lookup}: the decimal
 * {@code ScreeningDates} row IDs (as strings) sent by mbook.
 */
public record NewsEventLookupRequest(List<String> screeningDateIds) {
}
