package com.jeet.rest.responserecord.purchase;

import java.util.List;

public record TicketsResponse(List<TicketSummaryItem> tickets) {
}
