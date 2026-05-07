package com.soa.soap.endpoint;

import com.soa.soap.service.AuthService;
import com.example.auth.*;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

/**
 * SOAP Endpoint – 3 operation:
 *   1. RegisterUser
 *   2. LoginUser
 *   3. ValidateToken
 *
 * Namespace: http://example.com/auth
 * WSDL URL:  http://localhost:8081/ws/auth.wsdl
 */
@Endpoint
public class AuthEndpoint {

    private static final String NAMESPACE = "http://example.com/auth";

    private final AuthService authService;

    public AuthEndpoint(AuthService authService) {
        this.authService = authService;
    }

    // ── RegisterUser ─────────────────────────────────────────
    @PayloadRoot(namespace = NAMESPACE, localPart = "RegisterUserRequest")
    @ResponsePayload
    public RegisterUserResponse register(@RequestPayload RegisterUserRequest request) {
        String result = authService.register(request.getUsername(), request.getPassword());

        RegisterUserResponse response = new RegisterUserResponse();
        if ("SUCCESS".equals(result)) {
            response.setSuccess(true);
            response.setMessage("User registered successfully");
        } else if ("USERNAME_EXISTS".equals(result)) {
            response.setSuccess(false);
            response.setMessage("Username already exists");
        } else {
            response.setSuccess(false);
            response.setMessage("Registration failed");
        }
        return response;
    }

    // ── LoginUser ─────────────────────────────────────────────
    @PayloadRoot(namespace = NAMESPACE, localPart = "LoginUserRequest")
    @ResponsePayload
    public LoginUserResponse login(@RequestPayload LoginUserRequest request) {
        AuthService.LoginResult result = authService.login(request.getUsername(), request.getPassword());

        LoginUserResponse response = new LoginUserResponse();
        response.setSuccess(result.success());
        response.setMessage(result.message());

        if (result.success()) {
            response.setToken(result.token());
            response.setUserId(result.userId());
        }
        return response;
    }

    // ── ValidateToken ─────────────────────────────────────────
    @PayloadRoot(namespace = NAMESPACE, localPart = "ValidateTokenRequest")
    @ResponsePayload
    public ValidateTokenResponse validateToken(@RequestPayload ValidateTokenRequest request) {
        AuthService.ValidateResult result = authService.validateToken(request.getToken());

        ValidateTokenResponse response = new ValidateTokenResponse();
        response.setValid(result.valid());
        response.setMessage(result.message());

        if (result.valid() && result.userId() != null) {
            response.setUserId(result.userId());
        }
        return response;
    }
}
