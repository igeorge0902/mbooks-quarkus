package com.jeet.rest.requestbean;

import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.HeaderParam;

public class FullCheckoutParams {
    @HeaderParam("uuid")
    public String uuid;

    @FormParam("orderId")
    public String orderId;

    @FormParam("seatsToBeReserved")
    public String seatsToBeReserved;

    @FormParam("payment_method_nonce")
    public String nonce;

    public boolean isMissingRequiredValue() {
        return uuid == null || orderId == null || seatsToBeReserved == null
                || seatsToBeReserved.trim().isEmpty() || nonce == null || nonce.trim().isEmpty();
    }
}
