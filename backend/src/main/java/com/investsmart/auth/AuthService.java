package com.investsmart.auth;

import java.nio.charset.StandardCharsets;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.investsmart.common.exception.BusinessRuleException;
import com.investsmart.common.exception.ConflictException;
import com.investsmart.user.User;
import com.investsmart.user.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int BCRYPT_MAX_BYTES = 72;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User register(RegisterRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new BusinessRuleException("Password is too long.");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("E-mail already registered.");
        }

        User user = new User(request.email(), passwordEncoder.encode(request.password()), request.name());
        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("E-mail already registered.");
        }
    }
}