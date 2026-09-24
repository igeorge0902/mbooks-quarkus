package com.jeet.rest.responserecord.checkout;

import com.jeet.api.Seats;
import com.jeet.api.Ticket;

import java.math.BigDecimal;
import java.util.List;

public record FullCheckoutResponse(
        String ResponseText,
        int purchaseId,
        String AuthCode,
        String ResponseCode,
        String Status,
        BigDecimal Amount,
        String TaxAmount,
        String Success,
        List<Ticket> tickets,
        List<Seats> seatsforscreen) {
}
