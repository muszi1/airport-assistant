package com.example.backend.auth;

import com.example.backend.user.UserAccount;
import com.example.backend.user.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean authenticate(String username, String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            return false;
        }
        Optional<UserAccount> user = userRepository.findByUsernameIgnoreCase(username);
        return user.map(u -> encoder.matches(password, u.getPasswordHash())).orElse(false);
    }
}
