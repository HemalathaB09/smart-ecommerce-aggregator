
package com.smartcommerce.smart_commerce.controller;

import com.smartcommerce.smart_commerce.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import jakarta.servlet.http.HttpSession;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class UserController {

    private final UserService userService;

    private final AuthenticationManager authenticationManager;
    public UserController(
        UserService userService,
        AuthenticationManager authenticationManager) {
    this.userService = userService;
    this.authenticationManager = authenticationManager;
}

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(
            @RequestBody Map<String, String> request) {

        try {
            String message = userService.register(
                    request.get("name"),
                    request.get("email"),
                    request.get("password")
            );

            return ResponseEntity.ok(Map.of("message", message));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Registration failed."));
        }
    }

@PostMapping("/login")
public ResponseEntity<Map<String, String>> login(
        @RequestBody Map<String, String> request,
        HttpServletRequest servletRequest) {

    try {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.get("email").trim().toLowerCase(),
                        request.get("password")
                )
        );

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        servletRequest.getSession(true).setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                context
        );

        return ResponseEntity.ok(
                Map.of("message", "Login successful. Welcome, "
                        + authentication.getName() + "!")
        );

    } catch (Exception e) {
        SecurityContextHolder.clearContext();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Invalid email or password."));
    }
}

@GetMapping("/me")
public ResponseEntity<Map<String, String>> checkLogin(
        org.springframework.security.core.Authentication authentication) {

    if (authentication == null
            || !authentication.isAuthenticated()
            || authentication instanceof
                org.springframework.security.authentication.AnonymousAuthenticationToken) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Not logged in"));
    }

    return ResponseEntity.ok(
            Map.of("email", authentication.getName())
    );
}

@PostMapping("/logout")
public ResponseEntity<Map<String, String>> logout(
        HttpSession session) {

    session.invalidate();

    SecurityContextHolder.clearContext();

    return ResponseEntity.ok(
            Map.of("message", "Logged out successfully.")
    );
}
}
