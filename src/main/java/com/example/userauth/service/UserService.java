package com.example.userauth.service;

import com.example.userauth.event.EventPublisher;
import com.example.userauth.model.AuditLog;
import com.example.userauth.model.ERole;
import com.example.userauth.model.Role;
import com.example.userauth.model.User;
import com.example.userauth.repository.AuditLogRepository;
import com.example.userauth.repository.RoleRepository;
import com.example.userauth.repository.UserRepository;
import com.example.userauth.security.jwt.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private EventPublisher eventPublisher;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Transactional
    public User registerUser(String username, String email, String password, Set<String> strRoles) {
        User user = new User(username, email, encoder.encode(password));

        Set<Role> roles = new HashSet<>();

        if (strRoles == null) {
            Role userRole = roleRepository.findByName(ERole.ROLE_USER)
                    .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
            roles.add(userRole);
        } else {
            strRoles.forEach(role -> {
                switch (role.toLowerCase()) {
                    case "admin":
                        Role adminRole = roleRepository.findByName(ERole.ROLE_ADMIN)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(adminRole);
                        break;
                    default:
                        Role userRole = roleRepository.findByName(ERole.ROLE_USER)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(userRole);
                }
            });
        }

        user.setRoles(roles);
        User savedUser = userRepository.save(user);

        // Events and Audit
        eventPublisher.publishRegistrationEvent(email);
        auditLogRepository.save(new AuditLog("REGISTER", username, "User registered with email: " + email));

        return savedUser;
    }

    public String authenticateUser(String email, String password) {
        // Need to find username by email first for Spring Security auth
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: User not found with email: " + email));

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(), password));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        // Events and Audit
        eventPublisher.publishLoginEvent(email);
        auditLogRepository.save(new AuditLog("LOGIN", user.getUsername(), "User logged in"));

        return jwt;
    }

    @Cacheable(value = "users", key = "#username")
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
}
