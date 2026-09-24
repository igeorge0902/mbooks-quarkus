package com.jeet.rest.responserecord.purchase;

public record TicketSummaryItem(
        int ticketId,
        int price,
        double tax,
        String seats_seatNumber,
        String seats_seatRow,
        String movie_name,
        String venue_name,
        String screening_date,
        String screen_screenId,
        String movie_picture,
        String iMDB_url) {
}
