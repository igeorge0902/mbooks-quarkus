package com.jeet.rest.requestbean;

import jakarta.ws.rs.PathParam;

public class ScreeningDatesParams {
    @PathParam("locationId")
    public int locationId;

    @PathParam("movieId")
    public int movieId;
}
