package com.springboot.springsecurity.config;

import com.springboot.springsecurity.entity.Role;
import com.springboot.springsecurity.entity.User;
import com.springboot.springsecurity.repository.RoleRepository;
import com.springboot.springsecurity.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        initializeRoles();
        initializeUsers();
    }
    
    private void initializeRoles() {
        if (!roleRepository.findByName(Role.ERole.ROLE_USER).isPresent()) {
            Role userRole = Role.builder()
                    .name(Role.ERole.ROLE_USER)
                    .build();
            roleRepository.save(userRole);
        }
        
        if (!roleRepository.findByName(Role.ERole.ROLE_ADMIN).isPresent()) {
            Role adminRole = Role.builder()
                    .name(Role.ERole.ROLE_ADMIN)
                    .build();
            roleRepository.save(adminRole);
        }
    }
    
    private void initializeUsers() {
        if (!userRepository.existsByUsername("user")) {
            User user = User.builder()
                    .username("user")
                    .email("user@example.com")
                    .password(passwordEncoder.encode("password"))
                    .build();
            
            Set<Role> userRoles = new HashSet<>();
            Role userRole = roleRepository.findByName(Role.ERole.ROLE_USER)
                    .orElseThrow(() -> new RuntimeException("User Role not found"));
            userRoles.add(userRole);
            user.setRoles(userRoles);
            
            userRepository.save(user);
        }
        
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@example.com")
                    .password(passwordEncoder.encode("adminpassword"))
                    .build();
            
            Set<Role> adminRoles = new HashSet<>();
            Role adminRole = roleRepository.findByName(Role.ERole.ROLE_ADMIN)
                    .orElseThrow(() -> new RuntimeException("Admin Role not found"));
            adminRoles.add(adminRole);
            
            Role userRole = roleRepository.findByName(Role.ERole.ROLE_USER)
                    .orElseThrow(() -> new RuntimeException("User Role not found"));
            adminRoles.add(userRole);
            
            admin.setRoles(adminRoles);
            userRepository.save(admin);
        }
    }
}
