package dev.d76.finance.security.principal;

import dev.d76.finance.user.domain.model.User;
import dev.d76.finance.user.domain.model.UserStatus;
import lombok.Getter;
import lombok.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class UserPrincipal implements UserDetails {

    @Getter
    private final UUID userId;
    private final String email;
    private final String password; // only present when loading from DB
    private final Collection<? extends GrantedAuthority> authorities;
    private final UserStatus userStatus;

    // Database loading constructor
    public UserPrincipal(User user) {
        this.userId = user.getUserId(); // returns UUID from the value object
        this.email = user.getEmail();
        this.password = user.getPassword();
        this.userStatus = user.getStatus();
        this.authorities = List.of(
                new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
        );
    }

    // JWT reconstruction constructor (Stateless)
    public UserPrincipal(UUID userId, String email, List<String> roles) {
        this.userId = userId;
        this.email = email;
        this.password = null; // No password in JWT
        this.userStatus = UserStatus.ACTIVE; // Assume active if token is valid
        this.authorities = roles.stream()
                .map(SimpleGrantedAuthority::new)
                .toList();
    }

    public static UserPrincipal fromJwt(UUID userId, String email, List<String> roles) {
        return new UserPrincipal(userId, email, roles);
    }

    @Override
    public @NonNull Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public @Nullable String getPassword() {
        return password;
    }

    @Override
    public boolean isEnabled() {
        return UserStatus.ACTIVE.equals(userStatus);
    }

    @Override
    public @NonNull String getUsername() {
        return email;
    }
}