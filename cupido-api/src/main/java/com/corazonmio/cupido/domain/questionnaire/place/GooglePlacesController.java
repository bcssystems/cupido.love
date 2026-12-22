package com.corazonmio.cupido.domain.questionnaire.place;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.corazonmio.cupido.domain.questionnaire.place.dto.PlaceResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/places")
public class GooglePlacesController {
    private final GooglePlacesService googlePlacesService;

    @GetMapping("/{placeId}")
    public PlaceResponse getPlace(@PathVariable String placeId) {
        return googlePlacesService.getPlace(placeId);
    }
}
