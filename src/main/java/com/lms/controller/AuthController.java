package com.lms.controller;

import com.lms.model.*;
import com.lms.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, Object> body) {
        Long   id   = ((Number) body.get("userId")).longValue();
        String name = (String) body.get("name");
        String pass = (String) body.get("password");
        String role = (String) body.get("role");

        User user;
        if ("Student".equalsIgnoreCase(role)) {
            user = new Student(id, name, pass);
        } else if ("Faculty".equalsIgnoreCase(role)) {
            user = new Faculty(id, name, pass);
        } else {
            throw new IllegalArgumentException("Invalid role. Use 'Student' or 'Faculty'.");
        }

        User saved = authService.register(user);
        return ResponseEntity.ok(Map.of(
            "message", "Registered Successfully!",
            "userId",  saved.getUserId(),
            "name",    saved.getUserName(),
            "role",    role
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, Object> body) {
        Long   id   = ((Number) body.get("userId")).longValue();
        String pass = (String) body.get("password");
        User   user = authService.login(id, pass);
        return ResponseEntity.ok(Map.of(
            "userId", user.getUserId(),
            "name",   user.getUserName(),
            "role",   user.getRole()
        ));
    }
}
