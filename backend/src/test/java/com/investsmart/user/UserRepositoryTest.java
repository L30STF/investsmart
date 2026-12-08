package com.investsmart.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import com.investsmart.IntegrationTest;

@IntegrationTest
@Transactional
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void savesUserWithGeneratedV7IdAndTimestamps() {
        User saved = userRepository.saveAndFlush(new User("ana@example.com", "hash", "Ana"));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getId().version()).isEqualTo(7);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isEqualTo(saved.getCreatedAt());
        assertThat(saved.getDeletedAt()).isNull();
    }

    @Test
    void normalizesEmailToLowercase() {
        User saved = userRepository.saveAndFlush(new User("  Ana@Example.COM ", "hash", "Ana"));

        assertThat(saved.getEmail()).isEqualTo("ana@example.com");
    }

    @Test
    void findsActiveUserByEmail() {
        userRepository.saveAndFlush(new User("ana@example.com", "hash", "Ana"));

        assertThat(userRepository.findByEmailAndDeletedAtIsNull("ana@example.com")).isPresent();
    }

    @Test
    void doesNotFindSoftDeletedUserAmongActiveButKeepsEmailReserved() {
        User user = new User("ana@example.com", "hash", "Ana");
        user.setDeletedAt(Instant.now());
        userRepository.saveAndFlush(user);

        assertThat(userRepository.findByEmailAndDeletedAtIsNull("ana@example.com")).isEmpty();
        assertThat(userRepository.existsByEmail("ana@example.com")).isTrue();
    }

    @Test
    void rejectsDuplicateEmail() {
        userRepository.saveAndFlush(new User("ana@example.com", "hash", "Ana"));

        assertThatThrownBy(() ->
                userRepository.saveAndFlush(new User("ana@example.com", "hash", "Outra")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}