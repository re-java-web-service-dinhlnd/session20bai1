package com.session20_bai1.repository;

import com.session20_bai1.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {

    @Query("SELECT t FROM Token t WHERE t.employee.id = :employeeId AND t.revoked = false AND t.expired = false")
    List<Token> findAllValidTokensByEmployee(Long employeeId);

    Optional<Token> findByTokenValue(String tokenValue);
}
