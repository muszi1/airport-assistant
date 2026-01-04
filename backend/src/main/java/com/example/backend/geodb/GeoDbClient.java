package com.example.backend.geodb;

import com.example.backend.city.CityDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Component
public class GeoDbClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final String defaultCountry;
    private final int limit;

    public GeoDbClient(
            RestTemplate restTemplate,
            @Value("${geodb.base-url}") String baseUrl,
            @Value("${geodb.default-country:}") String defaultCountry,
            @Value("${geodb.limit:5}") int limit
    ) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
        this.defaultCountry = defaultCountry;
        this.limit = limit;
    }

    public Optional<CityDto> findCity(String namePrefix, String countryOverride) {
        if (!StringUtils.hasText(namePrefix)) {
            return Optional.empty();
        }

        List<GeoDbCity> candidates = query(namePrefix, countryOverride);
        if (candidates.isEmpty()) {
            String fallback = stripAccents(namePrefix);
            if (!fallback.equals(namePrefix)) {
                candidates = query(fallback, countryOverride);
            }
        }
        return candidates.stream()
                .min(Comparator.comparingInt(c -> score(namePrefix, c.name())))
                .map(c -> new CityDto(c.name(), c.latitude(), c.longitude()));
    }

    private List<GeoDbCity> query(String namePrefix, String countryOverride) {
        String countryFilter = StringUtils.hasText(countryOverride)
                ? countryOverride
                : defaultCountry;

        UriComponentsBuilder builder = UriComponentsBuilder
                .fromHttpUrl(baseUrl)
                .pathSegment("geo", "cities")
                .queryParam("namePrefix", namePrefix)
                .queryParam("limit", limit);

        if (StringUtils.hasText(countryFilter)) {
            builder.queryParam("countryIds", countryFilter);
        }

        GeoDbResponse response =
                restTemplate.getForObject(builder.toUriString(), GeoDbResponse.class);

        if (response == null || response.data() == null) {
            return List.of();
        }
        return response.data();
    }

    private static int score(String input, String candidate) {
        String a = normalize(input);
        String b = normalize(candidate);

        // prefix talalatok elorehozasa
        int lengthPenalty = Math.abs(a.length() - b.length());
        int prefixPenalty = b.startsWith(a) ? 0 : 5;
        return lengthPenalty + prefixPenalty;
    }

    private static String normalize(String value) {
        String lower = stripAccents(value).toLowerCase(Locale.ROOT).trim();
        return lower.replaceAll("\\s+", " ");
    }

    private static String stripAccents(String input) {
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{M}", "");
    }
}
