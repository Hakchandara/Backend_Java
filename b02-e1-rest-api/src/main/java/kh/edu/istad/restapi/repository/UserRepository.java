package kh.edu.istad.restapi.repository;

import kh.edu.istad.restapi.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    // return true if username exists, return false otherwise
    boolean existsByUsername(String username);

    // SELECT * FROM users WHERE username = ?
    Optional<User> findByUsername(String username);

    List<User> findByFullName(String fullName);

    Optional<User> findByUsernameAndPassword(String username, String password);

}
