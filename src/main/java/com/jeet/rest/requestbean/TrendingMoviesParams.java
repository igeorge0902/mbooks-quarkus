package com.jeet.rest.requestbean;

import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

public class TrendingMoviesParams {
    @QueryParam("days")
    @DefaultValue("30")
    public int days;

    @QueryParam("limit")
    @DefaultValue("10")
    public int limit;
}
