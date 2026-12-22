package com.corazonmio.cantame.domain.identityaccess.user;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.corazonmio.cantame.domain.identityaccess.security.AuthContext;
import com.corazonmio.cantame.domain.identityaccess.user.dto.response.UserResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;


@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    public UserResponse getMe(@AuthenticationPrincipal AuthContext auth) {
        return UserResponse.from(userService.getUserByIdOrThrow(auth.userId()));
    }
    
}
