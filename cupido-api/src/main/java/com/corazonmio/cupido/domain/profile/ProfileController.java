package com.corazonmio.cupido.domain.profile;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.corazonmio.cupido.domain.identityaccess.security.AuthContext;
import com.corazonmio.cupido.domain.profile.dto.request.UpdateProfileRequest;
import com.corazonmio.cupido.domain.profile.dto.response.ProfileResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users/me/profile")
public class ProfileController {
    private final ProfileService profileService;

    @GetMapping
    public ProfileResponse getProfile(@AuthenticationPrincipal AuthContext auth) {
        return ProfileResponse.from(profileService.getByUserIdOrThrow(auth.userId()));
    }

    @PutMapping
    public ProfileResponse updateProfile(@AuthenticationPrincipal AuthContext auth,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ProfileResponse.from(profileService.update(auth.userId(), request.toCommand()));
    }
}
