package com.security.controller;

import com.security.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * User Controller — accessible by ROLE_USER and ROLE_ADMIN.
 * Secured endpoints that require JWT token.
 *
 * @author Gonuguntala Jaikar Ramu
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    /**
     * GET /api/user/profile — Get current user's profile.
     * Uses @AuthenticationPrincipal to get logged-in user.
     */
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getProfile(@AuthenticationPrincipal User user) {
        Map<String, Object> profile = new HashMap<>();
        profile.put("id", user.getId());
        profile.put("name", user.getName());
        profile.put("email", user.getEmail());
        profile.put("role", user.getRole().name());
        return ResponseEntity.ok(profile);
    }

    /**
     * GET /api/user/dashboard — User dashboard.
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, String>> userDashboard(@AuthenticationPrincipal User user) {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Welcome to your dashboard, " + user.getName() + "!");
        response.put("role", user.getRole().name());
        return ResponseEntity.ok(response);
    }
}
