package dev.d76.finance.user.service;

import dev.d76.finance.auth.exception.AuthErrorCode;
import dev.d76.finance.user.dto.request.ChangeRoleRequest;
import dev.d76.finance.user.dto.request.CreateUserRequest;
import dev.d76.finance.user.dto.response.UserResponse;
import dev.d76.finance.user.exception.UserErrorCode;
import dev.d76.finance.user.domain.model.User;
import dev.d76.finance.user.repository.UserRepository;
import dev.d76.finance.user.domain.valueobject.Email;
import dev.d76.finance.user.domain.valueobject.RawPassword;
import dev.d76.spring.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder; // injected here, not in controller

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsUserByEmail_Value(request.email())) {
            throw new BusinessException(AuthErrorCode.EMAIL_ALREADY_REGISTERED);
        }

        var email = new Email(request.email());
        var rawPassword = new RawPassword(request.password());

        User user = User.createUser(email, rawPassword, passwordEncoder, request.role(), Instant.now());
        userRepository.save(user);

        return UserResponse.from(user);
    }

    @Transactional
    public void changeRole(ChangeRoleRequest request) {
        User user = userRepository.findByUserId_Value(request.userId())
                .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND));
        user.changeRole(request.role());
    }

    @Transactional
    public void activateUser(UUID userId) {
        User user = userRepository.findByUserId_Value(userId)
                .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND));

        user.activate(); // throws ACCOUNT_ALREADY_ACTIVE if already active
    }

    @Transactional
    public void blockUser(UUID userId) {
        User user = userRepository.findByUserId_Value(userId)
                .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND));

        user.block(); // throws ACCOUNT_NOT_ACTIVE if already blocked
    }

    public Optional<User> loadUserByEmail(String email) {
        return userRepository.findByEmail_Value(email);
    }
}