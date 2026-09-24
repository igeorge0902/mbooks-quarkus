package com.jeet.rest.requestbean;

import jakarta.ws.rs.PathParam;

public class MovieSearchParams {
    @PathParam("name")
    public String name;

    @PathParam("order")
    public String order;
}
