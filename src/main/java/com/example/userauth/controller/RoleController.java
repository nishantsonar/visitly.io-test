package com.example.userauth.controller;

import com.example.userauth.dto.RequestDTOs;
import com.example.userauth.dto.ResponseDTOs;
import com.example.userauth.model.ERole;
import com.example.userauth.model.Role;
import com.example.userauth.model.User;
import com.example.userauth.repository.RoleRepository;
import com.example.userauth.repository.UserRepository;
import com.example.userauth.service.RoleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class RoleController {
    @Autowired
    private RoleService roleService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @PostMapping("/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createRole(@Valid @RequestBody RequestDTOs.RoleRequest roleRequest) {
        try {
            ERole roleName = ERole.valueOf("ROLE_" + roleRequest.getName().toUpperCase());
            roleService.createRole(roleName);
            return ResponseEntity.ok(new ResponseDTOs.MessageResponse("Role created successfully!"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ResponseDTOs.MessageResponse("Error: Invalid role name."));
        }
    }

    @PostMapping("/users/{userId}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> assignRole(@PathVariable Long userId, @RequestBody Set<String> roles) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Error: User not found."));

        Set<Role> userRoles = new HashSet<>();
        roles.forEach(role -> {
            ERole roleName = ERole.valueOf("ROLE_" + role.toUpperCase());
            Role r = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new RuntimeException("Error: Role " + role + " not found."));
            userRoles.add(r);
        });

        user.setRoles(userRoles);
        userRepository.save(user);

        return ResponseEntity.ok(new ResponseDTOs.MessageResponse("Roles assigned successfully!"));
    }
}
