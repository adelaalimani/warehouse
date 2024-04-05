package com.adela.warehouse.utils;

public class ApiPath {

    private static final String BASE_URL = "/api/v1/";

    public static final String[] WHITE_LIST_PATHS = {
            BASE_URL + "user/change-password/**",
            BASE_URL + "auth/**",
            "/v2/api-docs",
            "/v3/api-docs",
            "/v3/api-docs/**",
            "/swagger-resources",
            "/swagger-resources/**",
            "/configuration/ui",
            "/configuration/security",
            "/swagger-ui/**",
            "/webjars/**",
            "/swagger-ui.html"
    };

    public static final String[] SYSTEM_ADMIN_API_PATHS = {
            BASE_URL + "user/**",
            BASE_URL + "order/update-deadline/**"
    };

    public static String[] CLIENT_API_PATHS = {
            BASE_URL + "order/**"
    };

    public static String[] WAREHOUSE_MANAGER_API_PATHS = {
            BASE_URL + "truck/**",
            BASE_URL + "warehouse/**",
            BASE_URL + "order/warehouse/**",
            BASE_URL + "warehouse/**",
            BASE_URL + "warehouse/status/**",
            BASE_URL + "delivery/**"
    };

    public static String LOGOUT_PATH = BASE_URL + "auth/logout";
}
