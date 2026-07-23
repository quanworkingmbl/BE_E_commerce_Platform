package com.ecommerce.config;

import com.ecommerce.module.auth.entity.Role;
import com.ecommerce.module.auth.entity.User;
import com.ecommerce.module.auth.repository.RoleRepository;
import com.ecommerce.module.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedRoles();
        seedUsers();
    }

    private void seedRoles() {
        createRoleIfMissing(Role.CUSTOMER, "Customer");
        createRoleIfMissing(Role.ADMIN, "Administrator");
        createRoleIfMissing(Role.STAFF, "Staff");
    }

    private void createRoleIfMissing(String name, String description) {
        if (roleRepository.findByName(name).isEmpty()) {
            roleRepository.save(Role.builder().name(name).description(description).build());
            log.info("Seeded role: {}", name);
        }
    }

    private void seedUsers() {
        Role adminRole = roleRepository.findByName(Role.ADMIN).orElseThrow();
        Role staffRole = roleRepository.findByName(Role.STAFF).orElseThrow();

        createUserIfMissing("admin@ecommerce.com", "System Admin", "Admin@123", Set.of(adminRole));
        createUserIfMissing("staff@ecommerce.com", "Staff User", "Staff@123", Set.of(staffRole));
    }

    private void createUserIfMissing(String email, String fullName, String rawPassword, Set<Role> roles) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        User user = User.builder()
                .email(email)
                .fullName(fullName)
                .password(passwordEncoder.encode(rawPassword))
                .roles(roles)
                .build();
        userRepository.save(user);
        log.info("Seeded user: {}", email);
    }
}
