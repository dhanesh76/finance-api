package dev.d76.finance.user.domain.model;

import dev.d76.finance.user.exception.UserErrorCode;
import dev.d76.finance.user.domain.valueobject.Email;
import dev.d76.finance.user.domain.valueobject.EncodedPassword;
import dev.d76.finance.user.domain.valueobject.RawPassword;
import dev.d76.finance.user.domain.valueobject.UserId;
import dev.d76.spring.exception.BusinessException;
import jakarta.persistence.*;
import lombok.Getter;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "user_id", nullable = false, unique = true))
    private UserId userId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "email", nullable = false, unique = true))
    private Email email;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "encoded_password", nullable = false))
    private EncodedPassword encodedPassword;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private UserStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected User() {
    }

    private User(Email email, EncodedPassword encodedPassword, Role role, Instant createdAt) {
        this.userId = new UserId();
        this.email = email;
        this.role = role;
        this.encodedPassword = encodedPassword;
        this.status = UserStatus.ACTIVE;
        this.createdAt = createdAt;
    }

    public static User createUser(Email email, RawPassword rawPassword, PasswordEncoder encoder, Role role, Instant now) {
        var encoded = new EncodedPassword(encoder.encode(rawPassword.value()));
        return new User(email, encoded, role, now);
    }

    // domain behaviors

    public void activate() {
        if (UserStatus.ACTIVE.equals(status)) {
            throw new BusinessException(UserErrorCode.ACCOUNT_ALREADY_ACTIVE);
        }
        this.status = UserStatus.ACTIVE;
    }

    public void block() {
        guardActiveUser();
        this.status = UserStatus.BLOCKED;
    }

    public void changeRole(Role newRole) {
        if (role.equals(newRole)) {
            throw new BusinessException(UserErrorCode.SAME_ROLE);
        }
        this.role = newRole;
    }

    // getters - for internal security

    public UUID getUserId() {
        return userId.value();
    }

    public String getEmail() {
        return email.value();
    }

    public String getPassword() {
        return encodedPassword.value();
    }

    public UserStatus getStatus() {
        return status;
    }

    public Role getRole() {return role;}

    public Instant getCreatedAt() {
        return createdAt;
    }

    // Guard
    private void guardActiveUser() {
        if (!UserStatus.ACTIVE.equals(status)) {
            throw new BusinessException(UserErrorCode.ACCOUNT_NOT_ACTIVE);
        }
    }
}