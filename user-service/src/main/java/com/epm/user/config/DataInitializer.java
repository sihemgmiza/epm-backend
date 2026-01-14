package com.epm.user.config;

import com.epm.user.entity.SysRole;
import com.epm.user.entity.SysUser;
import com.epm.user.repository.SysRoleRepository;
import com.epm.user.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final SysRoleRepository roleRepository;
    private final SysUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            // Create default roles if they don't exist
            createRoleIfNotExists("ADMIN", "Administrator", "Full system access",
                    Arrays.asList("*"));
            createRoleIfNotExists("HR_MANAGER", "HR Manager", "HR management access",
                    Arrays.asList("users:read", "users:write", "employees:read", "employees:write", "departments:read"));
            createRoleIfNotExists("MANAGER", "Manager", "Team management access",
                    Arrays.asList("employees:read", "objectives:read", "objectives:write", "interviews:read", "interviews:write"));
            createRoleIfNotExists("EMPLOYEE", "Employee", "Basic employee access",
                    Arrays.asList("profile:read", "profile:write", "objectives:read"));

            // Create default admin user if it doesn't exist
            if (!userRepository.existsByUsername("admin")) {
                SysRole adminRole = roleRepository.findByCode("ADMIN")
                        .orElseThrow(() -> new RuntimeException("Admin role not found"));

                SysUser admin = SysUser.builder()
                        .username("admin")
                        .email("admin@epm.local")
                        .passwordHash(passwordEncoder.encode("admin123"))
                        .isActive(true)
                        .isLdapUser(false)
                        .mustChangePassword(true)
                        .build();
                admin.addRole(adminRole);

                userRepository.save(admin);
                log.info("Created default admin user: admin / admin123");
            }

            log.info("Data initialization completed");
        };
    }

    private void createRoleIfNotExists(String code, String name, String description, List<String> permissions) {
        if (roleRepository.findByCode(code).isEmpty()) {
            SysRole role = SysRole.builder()
                    .code(code)
                    .name(name)
                    .description(description)
                    .permissions(permissions)
                    .isActive(true)
                    .build();
            roleRepository.save(role);
            log.info("Created role: {}", code);
        }
    }
}
