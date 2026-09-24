package com.jeet.rest.requestbean;

import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

public class FullTextMovieSearchParams {
    @QueryParam("match")
    public String match;

    @QueryParam("setFirstResult")
    @DefaultValue("0")
    public int setFirstResult;

    @QueryParam("category")
    @DefaultValue("")
    public String category;
}
