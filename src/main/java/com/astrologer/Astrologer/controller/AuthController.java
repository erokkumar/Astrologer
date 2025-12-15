package com.astrologer.Astrologer.controller;

import com.astrologer.Astrologer.dto.AuthRequest;
import com.astrologer.Astrologer.dto.SignupRequest;
import com.astrologer.Astrologer.jwt.JwtService;
import com.astrologer.Astrologer.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    // ⭐ SIGNUP (email + password)
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest req) {

        var user = userService.registerLocal(req.name, req.email, req.password);

        String token = jwtService.generateToken(user.getId(),
                Map.of("email", user.getEmail(), "provider", "LOCAL"));

        return ResponseEntity.ok(
                Map.of(
                        "ok", true,
                        "token", token,
                        "user", userService.toDto(user)
                )
        );
    }

    // ⭐ LOGIN (email + password)
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {

        var userOpt = userService.validateLocalLogin(req.email, req.password);

        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid credentials"));
        }

        var user = userOpt.get();

        String token = jwtService.generateToken(user.getId(),
                Map.of("email", user.getEmail(), "provider", user.getProvider()));

        return ResponseEntity.ok(
                Map.of(
                        "ok", true,
                        "token", token,
                        "user", userService.toDto(user)
                )
        );
    }
}
