package com.adela.warehouse.utils;

public class UserPermissions {

    public static final String[] WHITE_LIST_URL = {
            "/api/v1/user/change-password/**",
            "/api/v1/auth/**",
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

    public static final String[] SYSTEM_ADMIN_ENDPOINTS = {
            "/api/v1/user/**",
            "/api/v1/order/update-deadline/**"
    };

    public static String[] CLIENT_ENDPOINTS = {
            "/api/v1/order/**"
    };

    public static String[] WAREHOUSE_MANAGER_ENDPOINTS = {
            "/api/v1/truck/**",
            "/api/v1/warehouse/**",
            "/api/v1/order/warehouse/**",
            "/api/v1/warehouse/**",
            "/api/v1/warehouse/status/**",
            "/api/v1/delivery/**"
    };
}
