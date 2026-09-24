package com.jeet.rest.responsemapper;

import com.jeet.api.*;
import com.jeet.rest.responserecord.purchase.PurchaseSummaryItem;
import com.jeet.rest.responserecord.purchase.PurchasesResponse;
import com.jeet.rest.responserecord.purchase.TicketSummaryItem;
import com.jeet.rest.responserecord.purchase.TicketsResponse;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class PurchaseMapper {

    public PurchasesResponse toPurchases(List<Purchase> purchases) {
        return new PurchasesResponse(purchases.stream().map(purchase -> {
            Ticket ticket = purchase.getTicketsForPurchase().get(0);
            return new PurchaseSummaryItem(
                    String.valueOf(purchase.getPurchaseId()),
                    purchase.getOrderId(),
                    ticket.getScreen().getMovie().getName(),
                    ticket.getScreen().getMovie().getLarge_picture(),
                    String.valueOf(ticket.getScreen().getScreeningDates().getScreeningDate()),
                    ticket.getScreen().getScreeningDates().getVenues().getName(),
                    String.valueOf(purchase.getTime()));
        }).toList());
    }

    public TicketsResponse toTickets(List<Ticket> tickets) {
        return new TicketsResponse(tickets.stream().map(ticket -> new TicketSummaryItem(
                ticket.getTicketId(),
                ticket.getPrice(),
                ticket.getTax(),
                ticket.getSeats_seatNumber(),
                ticket.getSeats_seatRow(),
                ticket.getScreen().getMovie().getName(),
                ticket.getScreen().getScreeningDates().getVenues().getName(),
                ticket.getScreen().getScreeningDates().getScreeningDate().toString(),
                ticket.getScreen().getScreenId(),
                ticket.getScreen().getMovie().getLarge_picture(),
                ticket.getScreen().getMovie().getiMDB_url())).toList());
    }
}
