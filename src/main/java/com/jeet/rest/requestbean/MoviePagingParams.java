package com.jeet.rest.requestbean;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;

public class MoviePagingParams {
    @HeaderParam("X-Device")
    public String device;

    @QueryParam("setFirstResult")
    @DefaultValue("-1")
    public int setFirstResult;

    @QueryParam("category")
    @DefaultValue("")
    public String category;

    @Context
    public HttpServletRequest request;
}
