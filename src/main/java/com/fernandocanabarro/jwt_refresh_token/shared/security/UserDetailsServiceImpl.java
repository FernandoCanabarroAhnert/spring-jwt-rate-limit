package com.fernandocanabarro.jwt_refresh_token.shared.security;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.fernandocanabarro.jwt_refresh_token.auth.entities.Role;
import com.fernandocanabarro.jwt_refresh_token.auth.entities.User;
import com.fernandocanabarro.jwt_refresh_token.auth.projections.UserDetailsProjection;
import com.fernandocanabarro.jwt_refresh_token.auth.repositories.UserRepository;
import com.fernandocanabarro.jwt_refresh_token.shared.exceptions.UnauthorizedException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    
    private final UserRepository userRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        List<UserDetailsProjection> projections = userRepository.findUserAndRolesByEmail(username);
        if (projections.isEmpty()) {
            throw new UnauthorizedException("Invalid Credentials");
        }
        User user = new User();
        user.setEmail(username);
        user.setPassword(projections.get(0).getPassword());
        projections.forEach(projection -> {
            user.addRole(new Role(projection.getRoleId(), projection.getAuthority()));
        });
        return user;
    }

}
