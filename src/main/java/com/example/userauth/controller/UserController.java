package com.example.userauth.controller;

import com.example.userauth.dto.RequestDTOs;
import com.example.userauth.dto.ResponseDTOs;
import com.example.userauth.model.User;
import com.example.userauth.repository.UserRepository;
import com.example.userauth.security.services.UserDetailsImpl;
import com.example.userauth.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RequestDTOs.SignupRequest signUpRequest) {
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            return ResponseEntity.badRequest()
                    .body(new ResponseDTOs.MessageResponse("Error: Username is already taken!"));
        }

        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity.badRequest()
                    .body(new ResponseDTOs.MessageResponse("Error: Email is already in use!"));
        }

        userService.registerUser(signUpRequest.getUsername(),
                signUpRequest.getEmail(),
                signUpRequest.getPassword(),
                signUpRequest.getRole());

        return ResponseEntity.ok(new ResponseDTOs.MessageResponse("User registered successfully!"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody RequestDTOs.LoginRequest loginRequest) {
        String jwt = userService.authenticateUser(loginRequest.getEmail(), loginRequest.getPassword());
        return ResponseEntity.ok(new ResponseDTOs.JwtResponse(jwt, "Bearer"));
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Error: User not found."));

        List<String> roles = user.getRoles().stream()
                .map(item -> item.getName().name())
                .collect(Collectors.toList());

        return ResponseEntity.ok(new ResponseDTOs.UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                roles));
    }
}
