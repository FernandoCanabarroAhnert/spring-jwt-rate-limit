package com.fernandocanabarro.jwt_refresh_token.auth.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.fernandocanabarro.jwt_refresh_token.auth.entities.User;
import com.fernandocanabarro.jwt_refresh_token.auth.projections.UserDetailsProjection;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    @Query(nativeQuery = true, value = """
        SELECT u.email, u.password, r.id AS roleId, r.authority
        FROM users u
        INNER JOIN user_role ur ON ur.user_id = u.id
        INNER JOIN roles r ON ur.role_id = r.id
        WHERE u.email = :email
    """)
    List<UserDetailsProjection> findUserAndRolesByEmail(String email);
}
