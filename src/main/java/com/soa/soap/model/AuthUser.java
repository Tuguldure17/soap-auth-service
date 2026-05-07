package com.soa.soap.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Auth DB-д хадгалагдах хэрэглэгчийн мэдээлэл.
 * Зөвхөн authentication-д хэрэглэгдэнэ (username, password, token).
 * Profile мэдээлэл (name, email, bio...) нь JSON Service-ийн Profile DB-д байна.
 */
@Entity
@Table(name = "auth_users")
@Data
@NoArgsConstructor
public class AuthUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String username;

    @Column(nullable = false)
    private String passwordHash;

    @Column(length = 512)
    private String token;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public AuthUser(String username, String passwordHash) {
        this.username     = username;
        this.passwordHash = passwordHash;
        this.createdAt    = LocalDateTime.now();
    }
}
