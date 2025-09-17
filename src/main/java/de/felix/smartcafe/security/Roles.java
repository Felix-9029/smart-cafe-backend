package de.felix.smartcafe.security;

import lombok.Getter;

@Getter
public enum Roles {
    ADMIN("Admin"),
    MANAGER("Manager"),
    WAITER("Waiter"),
    USER("User");

    private final String roleName;

    Roles(String roleName) {
        this.roleName = roleName;
    }
}