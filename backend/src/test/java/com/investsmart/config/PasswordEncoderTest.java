package com.investsmart.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.investsmart.IntegrationTest;

@IntegrationTest
class PasswordEncoderTest {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void hashesWithBcryptAndNeverStoresPlainText() {
        String hash = passwordEncoder.encode("minhaSenha123");

        assertThat(hash).isNotEqualTo("minhaSenha123");
        assertThat(hash).startsWith("$2");
        assertThat(hash).hasSize(60);
    }

    @Test
    void sameRawPasswordProducesDifferentHashesButBothMatch() {
        String first = passwordEncoder.encode("minhaSenha123");
        String second = passwordEncoder.encode("minhaSenha123");

        assertThat(first).isNotEqualTo(second);
        assertThat(passwordEncoder.matches("minhaSenha123", first)).isTrue();
        assertThat(passwordEncoder.matches("minhaSenha123", second)).isTrue();
    }

    @Test
    void rejectsWrongPassword() {
        String hash = passwordEncoder.encode("minhaSenha123");

        assertThat(passwordEncoder.matches("outraSenha", hash)).isFalse();
    }
}