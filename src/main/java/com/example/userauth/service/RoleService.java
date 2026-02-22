package com.example.userauth.service;

import com.example.userauth.model.ERole;
import com.example.userauth.model.Role;
import com.example.userauth.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RoleService {
    @Autowired
    private RoleRepository roleRepository;

    public Role createRole(ERole name) {
        Role role = new Role();
        role.setName(name);
        return roleRepository.save(role);
    }

    public Optional<Role> findByName(ERole name) {
        return roleRepository.findByName(name);
    }
}
