package com.investsmart.user;

import java.time.Instant;
import java.util.Locale;

import com.investsmart.common.audit.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

    @Column(nullable = false, length = 254)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    public User(String email, String passwordHash, String name) {
        this.email = normalize(email);
        this.passwordHash = passwordHash;
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = normalize(email);
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}