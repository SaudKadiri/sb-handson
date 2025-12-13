package com.blest.auth.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.blest.auth.util.JwtAuthUtil;

import java.util.List;
import java.util.Optional;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/auth")
public class AuthController {

    private record UserCreds(String username, String password) {}
    private record AuthResponse(String message, Optional<String> token) {}

    private final JwtAuthUtil jwtAuthUtil;
    private final AuthenticationManager authenticationManager;
    
    public AuthController(JwtAuthUtil jwtAuthUtil, AuthenticationManager authenticationManager) {
        this.jwtAuthUtil = jwtAuthUtil;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody UserCreds userCreds) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(userCreds.username(), userCreds.password())
            );
            final List<String> roles = authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .filter(authority -> authority.startsWith("ROLE_"))
                    .toList();
            String jwtToken = jwtAuthUtil.generateToken(userCreds.username(), roles);
            return ResponseEntity.ok(new AuthResponse("Successfully Verifed", Optional.of(jwtToken)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new AuthResponse("Invalid credentials", Optional.empty()));
        }
    }
}
