package com.campus.placement.controller;

import com.campus.placement.config.SessionAuthHelper;
import com.campus.placement.dto.AuthUserResponse;
import com.campus.placement.dto.LoginRequest;
import com.campus.placement.dto.StudentRegisterRequest;
import com.campus.placement.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final SessionAuthHelper sessionAuthHelper;

    public AuthController(AuthService authService, SessionAuthHelper sessionAuthHelper) {
        this.authService = authService;
        this.sessionAuthHelper = sessionAuthHelper;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthUserResponse> register(@Valid @RequestBody StudentRegisterRequest request,
                                                     HttpServletRequest httpRequest) {
        AuthUserResponse user = authService.registerStudent(request);
        HttpSession session = httpRequest.getSession(true);
        sessionAuthHelper.storeUser(session, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthUserResponse> login(@Valid @RequestBody LoginRequest request,
                                                  HttpServletRequest httpRequest) {
        AuthUserResponse user = authService.login(request);
        HttpSession session = httpRequest.getSession(true);
        sessionAuthHelper.storeUser(session, user);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    @GetMapping("/me")
    public ResponseEntity<AuthUserResponse> currentUser(HttpServletRequest httpRequest) {
        AuthUserResponse user = sessionAuthHelper.requireAuthenticatedUser(httpRequest.getSession(false));
        return ResponseEntity.ok(user);
    }
}
