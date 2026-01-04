package com.example.backend.geodb;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeoDbCity(
        @JsonProperty("city") String name,
        double latitude,
        double longitude
) {
}
