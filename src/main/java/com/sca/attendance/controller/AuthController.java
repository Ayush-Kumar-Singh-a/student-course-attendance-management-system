package com.sca.attendance.controller;

import com.sca.attendance.dto.LoginRequest;
import com.sca.attendance.model.User;
import com.sca.attendance.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:8080", allowCredentials = "true")
public class AuthController {
    private final UserRepository users;

    public AuthController(UserRepository users) { this.users = users; }

    @PostMapping("/login")
    public Map<String,Object> login(@RequestBody LoginRequest req, HttpSession session) {
        User user = users.findByUsername(req.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (!user.getPassword().equals(req.getPassword()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");

        session.setAttribute("userId", user.getId());
        return Map.of("username", user.getUsername(), "role", user.getRole().name(),
                "studentId", user.getStudent() == null ? "" : user.getStudent().getId());
    }

    @GetMapping("/me")
    public Map<String,Object> me(HttpSession session) {
        Object id = session.getAttribute("userId");
        if (id == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        User user = users.findById((Long)id).orElseThrow();
        return Map.of("username", user.getUsername(), "role", user.getRole().name(),
                "studentId", user.getStudent() == null ? "" : user.getStudent().getId());
    }

    @PostMapping("/logout")
    public Map<String,String> logout(HttpSession session) {
        session.invalidate();
        return Map.of("message", "Logged out");
    }
}
