package dev.d76.finance.user.repository;

import dev.d76.finance.user.domain.model.User;
import dev.d76.finance.user.domain.valueobject.UserId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UserId> {
    Optional<User> findByEmail_Value(String email);

    Optional<User> findByUserId_Value(UUID userIdValue);

    boolean existsUserByEmail_Value(String emailValue);
}
