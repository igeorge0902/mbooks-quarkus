package com.jeet.rest;

import com.jeet.rest.responserecord.purchase.SuccessResponse;
import com.jeet.rest.responserecord.purchase.TicketsResponse;
import com.jeet.rest.requestbean.CancelTicketParams;
import com.jeet.service.booking.PurchaseService;
import com.jeet.utils.CustomExceptions;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Path("/rest")
@RequestScoped
public class PurchaseController {
    @Inject PurchaseService purchaseService;
    @Inject ApiResponseFactory responses;

    @GET
    @Path("/book/purchases")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllPurchases(@HeaderParam("uuid") String uuid) {
        var result = purchaseService.getAllPurchases(uuid);
        if (result.purchases().isEmpty()) {
            return responses.ok(Map.of());
        }
        return responses.ok(result);
    }

    @GET
    @Path("/book/purchases/tickets")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getTicketsPerPurchase(@QueryParam("purchaseId") String purchaseId) {
        if (purchaseService.rawTickets(Integer.parseInt(purchaseId)).isEmpty()) {
            throw new CustomExceptions("Error!", "No tickets available.");
        }
        TicketsResponse result = purchaseService.getTickets(Integer.parseInt(purchaseId));
        return responses.ok(result);
    }

    @POST
    @Path("/book/managepurchases")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.APPLICATION_JSON)
    public Response cancelTicket(@BeanParam CancelTicketParams params) {
        if (!params.ciphertext.equals(params.token)) {
            return responses.ok(Map.of("Error", "User not authorized!)"));
        }
        JSONArray ticketArray =
                new JSONObject(params.ticketsToBeCancelled.trim()).getJSONArray("ticketIds");
        List<Integer> ticketIds = new ArrayList<>();
        for (int i = 0; i < ticketArray.length(); i++) {
            ticketIds.add(Integer.parseInt(ticketArray.get(i).toString()));
        }
        if (!purchaseService.cancelTickets(ticketIds, Integer.parseInt(params.purchaseId.trim()))) {
            throw new CustomExceptions("Error!", "Something went wrong.");
        }
        return responses.ok(new SuccessResponse("true"));
    }

    @POST
    @Path("/book/deletepurchases")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.APPLICATION_JSON)
    public Response deletePurchase(@FormParam("purchaseId") String purchaseId) {
        if (!purchaseService.deletePurchase(Integer.parseInt(purchaseId.trim()))) {
            throw new CustomExceptions("Error!", "Something went wrong.");
        }
        return responses.ok(new SuccessResponse("true"));
    }
}
