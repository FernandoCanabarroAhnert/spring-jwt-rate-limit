package com.fernandocanabarro.jwt_refresh_token.auth.enums;

public enum RoleAuthority {
    
    ADMIN("ROLE_ADMIN"),
    USER("ROLE_USER");

    private String authority;

    private RoleAuthority(String authority) {
        this.authority = authority;
    }

    public String getAuthority() {
        return authority;
    }

    public static RoleAuthority fromValue(String authority) {
        for (RoleAuthority role : RoleAuthority.values()) {
            if (role.getAuthority().equals(authority)) {
                return role;
            }
        }
        return null;
    }

}
