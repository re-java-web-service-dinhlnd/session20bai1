package com.session20_bai1.service;

import com.session20_bai1.dto.AuthResponse;
import com.session20_bai1.dto.LoginRequest;
import com.session20_bai1.dto.RefreshTokenRequest;
import com.session20_bai1.entity.Employee;
import com.session20_bai1.entity.Token;
import com.session20_bai1.entity.TokenType;
import com.session20_bai1.repository.EmployeeRepository;
import com.session20_bai1.repository.TokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        Employee employee = employeeRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        String accessToken = jwtService.generateAccessToken(employee);
        String refreshToken = jwtService.generateRefreshToken(employee);

        revokeAllEmployeeTokens(employee);
        saveToken(employee, accessToken, TokenType.ACCESS);
        saveToken(employee, refreshToken, TokenType.REFRESH);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();
        String username = jwtService.extractUsername(refreshToken);

        Employee employee = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Token storedToken = tokenRepository.findByTokenValue(refreshToken)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if (storedToken.isRevoked() || storedToken.isExpired()) {
            throw new RuntimeException("Refresh token is no longer valid");
        }

        if (jwtService.isTokenExpired(refreshToken)) {
            storedToken.setExpired(true);
            tokenRepository.save(storedToken);
            throw new RuntimeException("Refresh token has expired");
        }

        String newAccessToken = jwtService.generateAccessToken(employee);
        saveToken(employee, newAccessToken, TokenType.ACCESS);

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public void logout(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return;
        }

        String jwt = authHeader.substring(7);
        String username = jwtService.extractUsername(jwt);

        Employee employee = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        revokeAllEmployeeTokens(employee);
        SecurityContextHolder.clearContext();
    }

    private void revokeAllEmployeeTokens(Employee employee) {
        List<Token> validTokens = tokenRepository.findAllValidTokensByEmployee(employee.getId());
        if (validTokens.isEmpty()) {
            return;
        }
        validTokens.stream()
                .forEach(token -> {
                    token.setRevoked(true);
                    token.setExpired(true);
                });
        tokenRepository.saveAll(validTokens);
    }

    private void saveToken(Employee employee, String tokenValue, TokenType tokenType) {
        Token token = Token.builder()
                .employee(employee)
                .tokenValue(tokenValue)
                .tokenType(tokenType)
                .revoked(false)
                .expired(false)
                .build();
        tokenRepository.save(token);
    }
}
