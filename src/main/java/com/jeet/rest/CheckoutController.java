package com.jeet.rest;

import com.jeet.rest.requestbean.FullCheckoutParams;
import com.jeet.service.CheckoutService;
import com.jeet.service.CheckoutService.CheckoutTransaction;
import com.jeet.service.booking.PaymentService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

@Path("/rest")
@RequestScoped
public class CheckoutController {
    @Inject CheckoutService checkoutService;
    @Inject PaymentService paymentService;
    @Inject ApiResponseFactory responses;

    @POST
    @Path("/book/payment/fullcheckout2")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response fullcheckout2(@BeanParam FullCheckoutParams params) throws InterruptedException {
        if (params.isMissingRequiredValue()) {
            return responses.error(
                    Response.Status.BAD_REQUEST,
                    Map.of("error", "Missing required parameters"));
        }
        CheckoutTransaction transactionresult = checkoutService.checkout(params);
        if (transactionresult.status().getFamily() != Response.Status.Family.SUCCESSFUL) {
            return responses.error(transactionresult.status(), transactionresult.body());
        }
        return responses.ok(transactionresult.body(), transactionresult.status());
    }

    @GET
    @Path("/book/payment/clientToken")
    @Produces(MediaType.APPLICATION_JSON)
    public Response clientToken() {
        String token = paymentService.generateClientToken();
        if (token == null) {
            return responses.error(Response.Status.NOT_FOUND, null);
        }
        return responses.ok(Map.of("clientToken", token));
    }
}
