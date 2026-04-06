package dev.d76.finance.user.dto.response;

import dev.d76.finance.user.domain.model.Role;
import dev.d76.finance.user.domain.model.User;
import dev.d76.finance.user.domain.model.UserStatus;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID userId,
        String email,
        Role role,
        UserStatus status,
        Instant createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getUserId(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}
