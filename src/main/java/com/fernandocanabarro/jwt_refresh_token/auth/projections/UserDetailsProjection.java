package com.fernandocanabarro.jwt_refresh_token.auth.projections;

public interface UserDetailsProjection {
    String getEmail();
    String getPassword();
    Long getRoleId();
    String getAuthority();
}
