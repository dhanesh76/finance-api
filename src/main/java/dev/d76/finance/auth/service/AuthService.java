package dev.d76.finance.auth.service;

import dev.d76.finance.auth.dto.request.LoginRequest;
import dev.d76.finance.auth.dto.response.LoginSuccess;
import dev.d76.finance.auth.exception.AuthErrorCode;
import dev.d76.finance.security.jwt.JwtService;
import dev.d76.finance.security.principal.UserPrincipal;
import dev.d76.finance.user.exception.UserErrorCode;
import dev.d76.spring.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public LoginSuccess login(LoginRequest request) {
        try {
            var authToken = new UsernamePasswordAuthenticationToken(request.email(), request.password());
            var auth = authenticationManager.authenticate(authToken);

            UserPrincipal principal = (UserPrincipal) Objects.requireNonNull(
                    auth.getPrincipal(), "Authentication principal must not be null"
            );

            String token = jwtService.generateToken(principal);

            return LoginSuccess.builder()
                    .status("LOGIN_SUCCESS")
                    .email(principal.getUsername())
                    .accessToken(token)
                    .issuedAt(Instant.now())
                    .build();

        } catch (DisabledException e){
            throw new BusinessException(UserErrorCode.ACCOUNT_NOT_ACTIVE);
        } catch (BadCredentialsException | UsernameNotFoundException ex) {
            throw new BusinessException(AuthErrorCode.INVALID_CREDENTIALS);
        }
    }
}