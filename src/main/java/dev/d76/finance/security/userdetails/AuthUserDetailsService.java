package dev.d76.finance.security.userdetails;

import dev.d76.finance.security.principal.UserPrincipal;
import dev.d76.finance.user.exception.UserErrorCode;
import dev.d76.finance.user.domain.model.User;
import dev.d76.finance.user.service.UserService;
import dev.d76.spring.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@NullMarked
@RequiredArgsConstructor
public class AuthUserDetailsService implements UserDetailsService {

    private final UserService userService;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userService.loadUserByEmail(email).
                orElseThrow(() -> new BusinessException(
                        UserErrorCode.USER_NOT_FOUND, "No user exists with: " + email));
        return new UserPrincipal(user);
    }
}
