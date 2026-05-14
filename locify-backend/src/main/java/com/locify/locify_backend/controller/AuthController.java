package com.locify.locify_backend.controller;

import com.locify.locify_backend.dto.AuthRequestDTO;
import com.locify.locify_backend.dto.AuthResponseDTO;
import com.locify.locify_backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public AuthResponseDTO login(
            @Valid @RequestBody AuthRequestDTO request
    ) {
        return authService.login(request);
    }
}