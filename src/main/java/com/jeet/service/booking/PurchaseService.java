package com.jeet.service.booking;

import com.jeet.api.Purchase;
import com.jeet.rest.responserecord.purchase.PurchasesResponse;
import com.jeet.rest.responserecord.purchase.TicketsResponse;
import com.jeet.db.DAO;
import com.jeet.rest.responsemapper.PurchaseMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

@ApplicationScoped
public class PurchaseService {

    @Inject
    DAO dao;

    @Inject
    PurchaseMapper mapper;

    public Purchase getBrainTreeCustomer(String uuid) {
        return dao.getBraintreeId(uuid);
    }

    public PurchasesResponse getAllPurchases(String uuid) {
        return mapper.toPurchases(dao.getPurchases(uuid));
    }

    public TicketsResponse getTickets(int purchaseId) {
        return mapper.toTickets(rawTickets(purchaseId));
    }

    public List<com.jeet.api.Ticket> rawTickets(int purchaseId) {
        return dao.getTicketPerPurchase(purchaseId);
    }

    public boolean cancelTickets(List<Integer> ticketIds, int purchaseId) {
        return dao.cancelTicket(ticketIds, purchaseId);
    }

    public boolean deletePurchase(int purchaseId) {
        return dao.deletePurchase(purchaseId);
    }

    public Purchase setBrainTreeCustomerId(String customerId, int purchaseId) {
        return dao.setBraintreeId(customerId, purchaseId);
    }
}
