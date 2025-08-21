package org.ac.cst8277.gasca.diana.repository;

import org.ac.cst8277.gasca.diana.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByToken(UUID token);
    Optional<User> findByUsername(String username);
}
