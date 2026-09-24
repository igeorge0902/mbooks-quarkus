package com.jeet.rest.requestbean;

import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.HeaderParam;

public class CancelTicketParams {
    @HeaderParam("Ciphertext")
    public String ciphertext;

    @HeaderParam("token2")
    public String token;

    @FormParam("purchaseId")
    public String purchaseId;

    @FormParam("ticketsToBeCancelled")
    public String ticketsToBeCancelled;
}
