package com.example.backend.user;

import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserInitializer {

    private final UserRepository repository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserInitializer(UserRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    void seedDefaults() {
        if (repository.count() > 0) {
            return;
        }

        List<String> defaultUsers = List.of("user");
        defaultUsers.stream()
                .filter(username -> repository.findByUsernameIgnoreCase(username).isEmpty())
                .map(this::createDefault)
                .forEach(repository::save);
    }

    private UserAccount createDefault(String username) {
        String hash = encoder.encode("password");
        return new UserAccount(username, hash);
    }
}
