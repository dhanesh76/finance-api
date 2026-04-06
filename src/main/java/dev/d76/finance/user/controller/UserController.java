package dev.d76.finance.user.controller;

import dev.d76.finance.user.dto.request.ChangeRoleRequest;
import dev.d76.finance.user.dto.request.CreateUserRequest;
import dev.d76.finance.user.dto.response.UserResponse;
import dev.d76.finance.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@RequestBody @Valid CreateUserRequest request) {
        return userService.createUser(request);
    }

    @PatchMapping("/role")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.OK)
    public void changeRole(@RequestBody @Valid ChangeRoleRequest request) {
        userService.changeRole(request);
    }

    @PutMapping("/{userId}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.OK)
    public void activateUser(@PathVariable UUID userId) {
        userService.activateUser(userId);
    }

    @PutMapping("/{userId}/block")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.OK)
    public void blockUser(@PathVariable UUID userId) {
        userService.blockUser(userId);
    }
}