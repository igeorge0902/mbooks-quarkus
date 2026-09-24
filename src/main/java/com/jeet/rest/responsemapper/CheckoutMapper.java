package com.jeet.rest.responsemapper;

import com.braintreegateway.Transaction;
import com.jeet.rest.responserecord.checkout.FullCheckoutResponse;
import com.jeet.api.Seats;
import com.jeet.api.Ticket;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;
import java.util.List;

@ApplicationScoped
public class CheckoutMapper {

    public FullCheckoutResponse toResponse(
            Transaction transaction,
            int purchaseId,
            BigDecimal totalAmount,
            BigDecimal totalTax,
            List<Ticket> tickets,
            List<Seats> seats) {
        return new FullCheckoutResponse(
                "hello",
                purchaseId,
                transaction.getProcessorAuthorizationCode().trim(),
                transaction.getProcessorResponseCode().trim(),
                transaction.getStatus().toString(),
                totalAmount,
                String.format("%.2f", totalTax),
                "true",
                tickets,
                seats);
    }
}
