package com.example.backend.history;

import org.springframework.stereotype.Service;

@Service
public class HistoryService {

    private final HistoryRepository repository;

    public HistoryService(HistoryRepository repository) {
        this.repository = repository;
    }

    public void log(String username, String city) {
        repository.save(new History(username, city));
    }
}
