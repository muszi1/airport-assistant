package com.example.backend.city;

import com.example.backend.geodb.GeoDbClient;
import com.example.backend.history.HistoryService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Optional;

@Service
public class CityService {

    private final GeoDbClient geoDbClient;
    private final HistoryService historyService;

    public CityService(GeoDbClient geoDbClient, HistoryService historyService) {
        this.geoDbClient = geoDbClient;
        this.historyService = historyService;
    }

    public Optional<CityDto> findCity(String namePrefix, String country, String username) {
        Optional<CityDto> result = geoDbClient.findCity(namePrefix, country);
        result.ifPresent(dto -> historyService.log(cleanUsername(username), dto.name()));
        return result;
    }

    private String cleanUsername(String username) {
        return StringUtils.hasText(username) ? username : "guest";
    }
}
