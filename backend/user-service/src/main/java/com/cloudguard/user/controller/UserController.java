
package com.cloudguard.user.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.cloudguard.user.dto.request.CreateUserProfileRequest;
import com.cloudguard.user.dto.request.UpdateProfileRequest;
import com.cloudguard.user.dto.response.UserProfileResponse;
import com.cloudguard.user.security.InternalApiKeyService;
import com.cloudguard.user.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final InternalApiKeyService internalApiKeyService;

    public UserController(
            UserService userService,
            InternalApiKeyService internalApiKeyService) {
        this.userService = userService;
        this.internalApiKeyService = internalApiKeyService;
    }

    // Internal endpoint: called by Auth Service after registration
    @PostMapping("/internal/profile")
    public ResponseEntity<?> createProfile(
            @RequestHeader(value = "X-Internal-API-Key", required = false)
            String apiKey,
            @Valid @RequestBody CreateUserProfileRequest request) {

        if (!internalApiKeyService.isValid(apiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid internal API key");
        }

        UserProfileResponse response = userService.createProfile(
                request.getUserId(),
                request.getName(),
                request.getEmail()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> getProfile(
            Authentication authentication) {

        String email = authentication.getName();
        UserProfileResponse response =
                userService.getProfileByEmail(email);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    public ResponseEntity<UserProfileResponse> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request) {

        String email = authentication.getName();
        UserProfileResponse response =
                userService.updateProfileByEmail(email, request);

        return ResponseEntity.ok(response);
    }
}
