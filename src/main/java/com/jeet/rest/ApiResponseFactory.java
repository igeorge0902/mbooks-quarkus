package com.jeet.rest;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;

import java.util.Date;

@ApplicationScoped
public class ApiResponseFactory {

    public Response ok(Object body) {
        return response(Response.Status.OK, body);
    }

    public Response ok(Object body, Response.Status status) {
        return response(status, body);
    }

    public Response error(Response.Status status, Object body) {
        return response(status, body);
    }

    public Response okLastModified(Object body) {
        return json(Response.status(Response.Status.OK), body).lastModified(new Date()).build();
    }

    public Response okPaged(Object body, String apiKey, NewCookie cookie) {
        return json(Response.status(Response.Status.OK), body)
                .header("APIKEY", apiKey)
                .lastModified(new Date())
                .cookie(cookie)
                .build();
    }

    private Response response(Response.Status status, Object body) {
        return json(Response.status(status), body).build();
    }

    private Response.ResponseBuilder json(Response.ResponseBuilder builder, Object body) {
        if (body != null) {
            builder.entity(body);
        }
        return builder.type(MediaType.APPLICATION_JSON);
    }
}
