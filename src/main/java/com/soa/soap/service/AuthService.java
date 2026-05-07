package com.soa.soap.service;

import com.soa.soap.model.AuthUser;
import com.soa.soap.repository.AuthUserRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

/**
 * Authentication бизнес логик.
 * - Register: username/password хадгалах (SHA-256 hash)
 * - Login:    token үүсгэж буцаах
 * - Validate: token шалгах
 */
@Service
public class AuthService {

    private final AuthUserRepository repo;

    public AuthService(AuthUserRepository repo) {
        this.repo = repo;
    }

    // ── Register ─────────────────────────────────────────────
    public String register(String username, String password) {
        if (repo.existsByUsername(username)) {
            return "USERNAME_EXISTS";
        }
        String hash = hashPassword(password);
        repo.save(new AuthUser(username, hash));
        return "SUCCESS";
    }

    // ── Login ─────────────────────────────────────────────────
    public LoginResult login(String username, String password) {
        Optional<AuthUser> opt = repo.findByUsername(username);

        if (opt.isEmpty()) {
            return new LoginResult(false, null, null, "User not found");
        }

        AuthUser user = opt.get();
        if (!user.getPasswordHash().equals(hashPassword(password))) {
            return new LoginResult(false, null, null, "Invalid password");
        }

        // Token үүсгэх
        String token = UUID.randomUUID().toString().replace("-", "") +
                       UUID.randomUUID().toString().replace("-", "");
        user.setToken(token);
        repo.save(user);

        return new LoginResult(true, token, user.getId(), "Login successful");
    }

    // ── ValidateToken ─────────────────────────────────────────
    public ValidateResult validateToken(String token) {
        if (token == null || token.isBlank()) {
            return new ValidateResult(false, null, "Token is empty");
        }
        Optional<AuthUser> opt = repo.findByToken(token);
        if (opt.isEmpty()) {
            return new ValidateResult(false, null, "Invalid or expired token");
        }
        return new ValidateResult(true, opt.get().getId(), "Token is valid");
    }

    // ── Password hashing (SHA-256) ────────────────────────────
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    // ── Result records ────────────────────────────────────────
    public record LoginResult(boolean success, String token, Long userId, String message) {}
    public record ValidateResult(boolean valid, Long userId, String message) {}
}
