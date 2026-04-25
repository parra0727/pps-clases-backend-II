package co.edu.cesde.pps.web.controller;

public final class ApiRoutes {

    public static final String API_V1     = "/api/v1";
    public static final String AUTH       = API_V1 + "/auth";
    public static final String USERS      = API_V1 + "/users";
    public static final String ME         = USERS + "/me";
    public static final String ADDRESSES  = ME + "/addresses";
    public static final String CART       = API_V1 + "/cart";
    public static final String ORDERS     = API_V1 + "/orders";
    public static final String PRODUCTS   = API_V1 + "/products";
    public static final String CATEGORIES = API_V1 + "/categories";
    public static final String ADMIN      = API_V1 + "/admin";
    public static final String ADMIN_USERS    = ADMIN + "/users";
    public static final String ADMIN_PRODUCTS = ADMIN + "/products";

    private ApiRoutes() {}
}
