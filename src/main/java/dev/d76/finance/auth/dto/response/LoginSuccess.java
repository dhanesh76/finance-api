package dev.d76.finance.auth.dto.response;

import lombok.Builder;

import java.time.Instant;

@Builder
public record LoginSuccess(
        String status,
        String email,
        String accessToken,
        Instant issuedAt
) {
}

