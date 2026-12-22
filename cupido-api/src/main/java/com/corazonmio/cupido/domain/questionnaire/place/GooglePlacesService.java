package com.corazonmio.cupido.domain.questionnaire.place;

import com.corazonmio.cupido.domain.questionnaire.place.dto.PlaceResponse;

public interface GooglePlacesService {
    PlaceResponse getPlace(String placeId);
}
