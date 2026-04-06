package dev.d76.finance.user.dto.request;

import dev.d76.finance.user.domain.model.Role;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ChangeRoleRequest(@NotNull UUID userId, @NotNull Role role) {
}
