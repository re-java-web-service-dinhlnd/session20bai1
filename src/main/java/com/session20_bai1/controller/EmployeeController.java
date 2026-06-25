package com.session20_bai1.controller;

import com.session20_bai1.entity.Employee;
import com.session20_bai1.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeRepository employeeRepository;

    @GetMapping
    public ResponseEntity<List<String>> getAllEmployees() {
        List<String> employeeNames = employeeRepository.findAll().stream()
                .map(Employee::getUsername)
                .collect(Collectors.toList());
        return ResponseEntity.ok(employeeNames);
    }

    @GetMapping("/profile")
    public ResponseEntity<String> getProfile(Authentication authentication) {
        return ResponseEntity.ok("Hello, " + authentication.getName() + "! You are authenticated.");
    }
}
