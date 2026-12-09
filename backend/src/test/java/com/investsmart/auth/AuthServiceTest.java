package com.investsmart.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.investsmart.IntegrationTest;
import com.investsmart.common.exception.BusinessRuleException;
import com.investsmart.common.exception.ConflictException;
import com.investsmart.user.User;
import com.investsmart.user.UserRepository;

@IntegrationTest
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registersUserStoringOnlyTheHashedPassword() {
        User saved = authService.register(new RegisterRequest("Ana", "ana@example.com", "senha1234"));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getPasswordHash()).isNotEqualTo("senha1234");
        assertThat(passwordEncoder.matches("senha1234", saved.getPasswordHash())).isTrue();
    }

    @Test
    void normalizesNameAndEmail() {
        User saved = authService.register(new RegisterRequest("  Ana  ", "  ANA@Example.com ", "senha1234"));

        assertThat(saved.getName()).isEqualTo("Ana");
        assertThat(saved.getEmail()).isEqualTo("ana@example.com");
    }

    @Test
    void rejectsDuplicateEmailIgnoringCase() {
        authService.register(new RegisterRequest("Ana", "ana@example.com", "senha1234"));

        assertThatThrownBy(() ->
                authService.register(new RegisterRequest("Outra", "ANA@example.com", "senha1234")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void rejectsEmailOfSoftDeletedAccount() {
        User deleted = new User("ana@example.com", "hash", "Ana");
        deleted.setDeletedAt(Instant.now());
        userRepository.saveAndFlush(deleted);

        assertThatThrownBy(() ->
                authService.register(new RegisterRequest("Ana", "ana@example.com", "senha1234")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void rejectsPasswordLongerThan72Bytes() {
        String password = "ç".repeat(37);

        assertThat(password).hasSize(37);
        assertThatThrownBy(() ->
                authService.register(new RegisterRequest("Ana", "ana@example.com", password)))
                .isInstanceOf(BusinessRuleException.class);
    }
}