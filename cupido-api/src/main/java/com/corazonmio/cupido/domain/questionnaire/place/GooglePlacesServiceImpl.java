package com.corazonmio.cupido.domain.questionnaire.place;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.corazonmio.cupido.domain.questionnaire.place.dto.PlaceResponse;
import com.corazonmio.cupido.domain.questionnaire.place.exception.GooglePlaceLookupException;
import com.corazonmio.cupido.domain.questionnaire.place.exception.GooglePlacesNotConfiguredException;
import com.corazonmio.cupido.domain.questionnaire.place.exception.InvalidPlaceIdException;
import com.corazonmio.cupido.infrastructure.config.GooglePlacesProperties;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GooglePlacesServiceImpl implements GooglePlacesService {
    private static final String FIELD_MASK = "id,displayName,formattedAddress,location";

    private final RestClient.Builder restClientBuilder;
    private final GooglePlacesProperties properties;

    @Override
    public PlaceResponse getPlace(String placeId) {
        validatePlaceId(placeId);
        if (properties.apiKey() == null || properties.apiKey().isBlank()) {
            throw new GooglePlacesNotConfiguredException();
        }

        try {
            GooglePlaceResponse place = restClientBuilder.clone()
                    .baseUrl(properties.baseUrl())
                    .build()
                    .get()
                    .uri(uriBuilder -> uriBuilder.path("/places/{placeId}").build(placeId))
                    .header("X-Goog-Api-Key", properties.apiKey())
                    .header("X-Goog-FieldMask", FIELD_MASK)
                    .header(HttpHeaders.ACCEPT, "application/json")
                    .retrieve()
                    .body(GooglePlaceResponse.class);

            if (place == null) throw new GooglePlaceLookupException();
            return new PlaceResponse(
                    place.id(),
                    place.displayName() == null ? null : place.displayName().text(),
                    place.formattedAddress(),
                    place.location() == null ? null : place.location().latitude(),
                    place.location() == null ? null : place.location().longitude());
        } catch (RestClientException ex) {
            throw new GooglePlaceLookupException();
        }
    }

    private void validatePlaceId(String placeId) {
        if (placeId == null || !placeId.matches("[A-Za-z0-9_-]{1,200}")) {
            throw new InvalidPlaceIdException();
        }
    }

    private record GooglePlaceResponse(
            String id,
            DisplayName displayName,
            String formattedAddress,
            Location location) {
    }

    private record DisplayName(String text) {
    }

    private record Location(Double latitude, Double longitude) {
    }
}
