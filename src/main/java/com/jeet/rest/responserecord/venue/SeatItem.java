package com.jeet.rest.responserecord.venue;

public record SeatItem(
        int seatId,
        String seatNumber,
        String seatRow,
        String isReserved,
        int price,
        double tax) {
}
