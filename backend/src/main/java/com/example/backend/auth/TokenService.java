package com.example.backend.auth;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class TokenService {

    public String issueToken(String username) {
        return username + "-" + UUID.randomUUID();
    }
}
