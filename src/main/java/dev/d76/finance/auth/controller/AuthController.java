package dev.d76.finance.auth.controller;


import dev.d76.finance.auth.dto.request.LoginRequest;
import dev.d76.finance.auth.dto.response.LoginSuccess;
import dev.d76.finance.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@NullMarked
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    ResponseEntity<LoginSuccess> login(@RequestBody @Valid LoginRequest request) {
        var result = authService.login(request);
        return ResponseEntity.ok(result);
    }
}