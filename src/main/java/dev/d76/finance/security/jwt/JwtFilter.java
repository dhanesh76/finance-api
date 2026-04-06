package dev.d76.finance.security.jwt;

import dev.d76.finance.security.principal.UserPrincipal;
import dev.d76.spring.exception.BusinessException;
import dev.d76.spring.exception.autoconfigure.web.ApiErrorResponse;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (header != null && header.startsWith("Bearer ")) {
            try {
                String token = header.substring(7);
                Claims claims = jwtService.extractClaims(token);

                UUID userId = UUID.fromString(claims.getSubject());
                String email = claims.get("email", String.class);

                @SuppressWarnings("unchecked")
                List<String> roles = claims.get("roles", List.class);

                if (roles != null) {
                    UserPrincipal principal = UserPrincipal.fromJwt(userId, email, roles);

                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(
                                    principal,
                                    null,
                                    principal.getAuthorities()
                            );

                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (BusinessException e) {
                var errorCode = e.getErrorCode();

                response.setStatus(errorCode.getHttpStatus());
                response.setContentType(MediaType.APPLICATION_JSON.getType());

                var errorResponse = ApiErrorResponse.builderFrom(errorCode, request).build();
                response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }
}