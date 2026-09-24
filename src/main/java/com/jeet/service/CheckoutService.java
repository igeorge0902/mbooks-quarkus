package com.jeet.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.braintreegateway.Result;
import com.braintreegateway.Transaction;
import com.braintreegateway.TransactionRequest;
import com.jeet.api.Purchase;
import com.jeet.api.Seats;
import com.jeet.api.Ticket;
import com.jeet.rest.responsemapper.CheckoutMapper;
import com.jeet.rest.requestbean.FullCheckoutParams;
import com.jeet.service.booking.PaymentService;
import com.jeet.service.booking.PurchaseService;
import com.jeet.service.booking.TicketService;
import com.jeet.utils.CustomExceptions;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class CheckoutService {
    @Inject TicketService ticketService;
    @Inject PaymentService paymentService;
    @Inject PurchaseService purchaseService;
    @Inject CheckoutMapper mapper;

    public CheckoutTransaction checkout(FullCheckoutParams params) throws InterruptedException {
        JSONObject request = new JSONObject(params.seatsToBeReserved.trim());
        JSONArray seats = request.getJSONArray("seatsToBeReserved");
        List<Ticket> tickets = new ArrayList<>();
        List<Integer> ticketIds = new ArrayList<>();
        List<Seats> updatedSeats = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal totalTax = BigDecimal.ZERO;
        int purchaseId = 0;

        for (int i = 0; i < seats.length(); i++) {
            JSONObject seat = seats.getJSONObject(i);
            int screeningDateId = seat.getInt("screeningDateId");
            try {
                tickets = ticketService.reserveTickets(
                        screeningDateId,
                        seat.getString("seat").split("-"),
                        params.uuid,
                        params.orderId);
            } catch (CustomExceptions exception) {
                ticketService.rollbackTickets(ticketIds, purchaseId);
                return new CheckoutTransaction(
                        Response.Status.OK,
                        new ReservationFailureResponse(
                                "Tickets are already sold!",
                                "true",
                                customExceptionMessage(exception)));
            }

            ticketIds = tickets.stream().map(Ticket::getTicketId).toList();
            purchaseId = tickets.get(0).getPurchase().getPurchaseId();
            updatedSeats.addAll(ticketService.getUpdatedSeats(screeningDateId));
            for (Ticket ticket : tickets) {
                BigDecimal price = BigDecimal.valueOf(ticket.getPrice());
                BigDecimal tax = price.multiply(BigDecimal.valueOf(ticket.getTax()));
                totalAmount = totalAmount.add(price).add(tax);
                totalTax = totalTax.add(tax);
            }
        }

        Purchase customer = purchaseService.getBrainTreeCustomer(params.uuid);
        String customerId = paymentService.getOrCreateCustomerId(params.uuid, customer);
        purchaseService.setBrainTreeCustomerId(customerId, purchaseId);
        TransactionRequest transactionRequest = new TransactionRequest()
                .merchantAccountId("testcompany")
                .customerId(customerId)
                .amount(totalAmount.setScale(2, RoundingMode.HALF_UP))
                .taxAmount(totalTax.setScale(2, RoundingMode.HALF_UP))
                .paymentMethodNonce(params.nonce.trim())
                .options()
                .submitForSettlement(true)
                .done();
        Result<Transaction> result = paymentService.processTransaction(transactionRequest);
        if (!result.isSuccess()) {
            ticketService.rollbackTickets(ticketIds, purchaseId);
            return new CheckoutTransaction(
                    Response.Status.OK,
                    new TransactionFailureResponse(result.getMessage()));
        }

        Transaction transaction = result.getTarget();
        return new CheckoutTransaction(
                Response.Status.OK,
                mapper.toResponse(
                        transaction,
                        tickets.get(0).getPurchase().getPurchaseId(),
                        totalAmount,
                        totalTax,
                        tickets,
                        updatedSeats));
    }

    private String customExceptionMessage(CustomExceptions exception) {
        if (exception == null) {
            return "Booking failed.";
        }
        Response response = exception.getResponse();
        if (response != null && response.getEntity() != null) {
            String message = response.getEntity().toString();
            if (!message.isBlank()) {
                return message;
            }
        }
        String message = exception.getMessage();
        return message == null || message.isBlank() ? "Booking failed." : message;
    }

    public record CheckoutTransaction(Response.Status status, Object body) {
    }

    public record ReservationFailureResponse(String Error, String Success, String Message) {
    }

    public record TransactionFailureResponse(
            @JsonProperty("Error with Transaction") String message) {
    }
}
