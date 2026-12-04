package com.example.b1s20.repository;

import com.example.b1s20.entity.Token;
import com.example.b1s20.entity.TokenType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token, Long> {

    Optional<Token> findByTokenValue(String tokenValue);

    List<Token> findByEmployeeIdAndRevokedFalseAndExpiredFalse(Long employeeId);

    List<Token> findByEmployeeIdAndTokenType(Long employeeId, TokenType tokenType);
}
