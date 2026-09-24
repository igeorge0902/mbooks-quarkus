package com.jeet.rest;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ApiResponseFactoryTest {
    private final ApiResponseFactory factory = new ApiResponseFactory();

    @Test
    void buildsDefaultSuccessResponse() {
        Map<String, String> body = Map.of("result", "ok");

        Response response = factory.ok(body);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertSame(body, response.getEntity());
        assertEquals(MediaType.APPLICATION_JSON_TYPE, response.getMediaType());
    }

    @Test
    void buildsExplicitSuccessResponse() {
        Object body = new Object();

        Response response = factory.ok(body, Response.Status.CREATED);

        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        assertSame(body, response.getEntity());
        assertEquals(MediaType.APPLICATION_JSON_TYPE, response.getMediaType());
    }

    @Test
    void buildsExplicitErrorResponse() {
        Map<String, String> body = Map.of("error", "conflict");

        Response response = factory.error(Response.Status.CONFLICT, body);

        assertEquals(Response.Status.CONFLICT.getStatusCode(), response.getStatus());
        assertSame(body, response.getEntity());
        assertEquals(MediaType.APPLICATION_JSON_TYPE, response.getMediaType());
    }
}
