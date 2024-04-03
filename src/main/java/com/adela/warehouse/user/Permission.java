package com.adela.warehouse.user;

import lombok.Getter;

@Getter
public enum Permission {

    SYSTEM_ADMIN_PERMISSION("admin"),
    WAREHOUSE_PERMISSION("manager"),
    CLIENT_PERMISSION("client");

    private final String permission;

    Permission(String permission) {
        this.permission = permission;
    }
}
