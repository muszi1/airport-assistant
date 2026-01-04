package com.example.backend.geodb;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeoDbResponse(List<GeoDbCity> data) {
}
