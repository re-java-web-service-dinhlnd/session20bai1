package com.session20_bai1.config;

import com.session20_bai1.entity.Employee;
import com.session20_bai1.entity.Role;
import com.session20_bai1.repository.EmployeeRepository;
import com.session20_bai1.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (roleRepository.count() == 0) {
            Role adminRole = roleRepository.save(Role.builder().name("ROLE_ADMIN").build());
            Role userRole = roleRepository.save(Role.builder().name("ROLE_USER").build());

            employeeRepository.save(Employee.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .active(true)
                    .roles(Set.of(adminRole, userRole))
                    .build());

            employeeRepository.save(Employee.builder()
                    .username("user")
                    .password(passwordEncoder.encode("user123"))
                    .active(true)
                    .roles(Set.of(userRole))
                    .build());
        }
    }
}
