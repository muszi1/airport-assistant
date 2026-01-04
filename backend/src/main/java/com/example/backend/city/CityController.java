package com.example.backend.city;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
public class CityController {

    private final CityService cityService;

    public CityController(CityService cityService) {
        this.cityService = cityService;
    }

    @GetMapping("/api/cities")
    public ResponseEntity<CityDto> findCity(
            @RequestParam("namePrefix") String namePrefix,
            @RequestParam(value = "country", required = false) String country,
            @RequestParam("username") String username
    ) {
        Optional<CityDto> result = cityService.findCity(namePrefix, country, username);
        return result
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
}
