package com.corazonmio.cupido.domain.questionnaire.place.dto;

public record PlaceResponse(
        String placeId,
        String name,
        String address,
        Double latitude,
        Double longitude) {
}
