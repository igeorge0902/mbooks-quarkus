package com.jeet.service.booking;

import com.jeet.api.Seats;
import com.jeet.api.Ticket;
import com.jeet.db.DAO;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.Arrays;
import java.util.List;

@ApplicationScoped
public class TicketService {
    @Inject
    DAO dao;

    public List<Ticket> reserveTickets(int screeningDateId, String[] seats, String uuid, String orderId) throws InterruptedException {
        return dao.bookTickets(screeningDateId, Arrays.asList(seats), uuid, orderId).stream()
                .map(ticket -> {
                    Ticket result = new Ticket();
                    result.setTicketId(ticket.getTicketId());
                    result.setPrice(ticket.getPrice());
                    result.setTax(ticket.getTax());
                    result.setSeats_seatNumber(ticket.getSeats_seatNumber());
                    result.setSeats_seatRow(ticket.getSeats_seatRow());
                    result.setScreen_screenId(ticket.getScreen().getScreenId());
                    result.setMovie_name(ticket.getScreen().getMovie().getName());
                    result.setPurchase(ticket.getPurchase());
                    return result;
                }).toList();
    }

    public List<Seats> getUpdatedSeats(int screeningDateId) throws InterruptedException {
        return dao.updatetedSeats(screeningDateId).stream()
                .map(seat -> new Seats(
                        seat.getSeatId(),
                        seat.getSeatNumber(),
                        seat.getSeatRow(),
                        seat.getIsReserved(),
                        seat.getPrice(),
                        seat.getTax()))
                .toList();
    }

    public void rollbackTickets(List<Integer> tickets, int purchaseId) throws InterruptedException {
        if (!tickets.isEmpty()) {
            dao.cancelTicket(tickets, purchaseId);
        }
    }
}
