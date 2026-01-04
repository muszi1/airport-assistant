package com.example.backend.history;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "history")
public class History {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    @Column(name = "searched_city", nullable = false)
    private String searchedCity;

    @Column(name = "searched_at", nullable = false)
    private OffsetDateTime searchedAt;

    protected History() {
    }

    public History(String username, String searchedCity) {
        this.username = username;
        this.searchedCity = searchedCity;
    }

    @PrePersist
    void prePersist() {
        if (searchedAt == null) {
            searchedAt = OffsetDateTime.now(ZoneOffset.UTC);
        }
    }

    public String getUsername() {
        return username;
    }

    public String getSearchedCity() {
        return searchedCity;
    }

    public OffsetDateTime getSearchedAt() {
        return searchedAt;
    }
}
