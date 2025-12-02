package com.dlos.auth_service.controller;

import com.dlos.auth_service.config.JwtUtil;
import com.dlos.auth_service.dto.LoginRequest;
import com.dlos.auth_service.dto.LoginResponse;
import com.dlos.auth_service.dto.RegisterRequest;
import com.dlos.auth_service.dto.UserResponse;
import com.dlos.auth_service.model.User;
import com.dlos.auth_service.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest req) {
        Set<String> roles = req.getRoles();
        if(roles==null || roles.isEmpty()){
            roles= Set.of("CUSTOMER");
        }

        User created = userService.register(req.getUsername().trim(), req.getPassword(), roles);
        UserResponse resp = new UserResponse(created.getUsername(), created.getRoles());
        return ResponseEntity.created(URI.create("/users/" + created.getId())).body(resp);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login (@Valid @RequestBody LoginRequest req){
        var userOpt = userService.login(req.getUsername().trim(), req.getPassword());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body("Invalid username or password");
        }
        User user = userOpt.get();
        String token = jwtUtil.generateToken(user.getUsername(), user.getRoles());
        return ResponseEntity.ok(new LoginResponse(token));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(org.springframework.security.core.Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }
        String username = authentication.getName();
        Set<String> roles = authentication.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .collect(Collectors.toSet());
        return ResponseEntity.ok(new UserResponse(username, roles));
    }
}
