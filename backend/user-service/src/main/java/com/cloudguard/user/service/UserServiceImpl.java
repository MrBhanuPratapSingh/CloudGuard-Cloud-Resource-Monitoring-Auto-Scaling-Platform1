
package com.cloudguard.user.service;

import org.springframework.stereotype.Service;

import com.cloudguard.user.dto.request.UpdateProfileRequest;
import com.cloudguard.user.dto.response.UserProfileResponse;
import com.cloudguard.user.entity.UserProfile;
import com.cloudguard.user.repository.UserProfileRepository;

@Service
public class UserServiceImpl implements UserService {

    private final UserProfileRepository userProfileRepository;

    public UserServiceImpl(
            UserProfileRepository userProfileRepository) {

        this.userProfileRepository = userProfileRepository;
    }

    // ==========================================
    // GET PROFILE
    // ==========================================

    @Override
    public UserProfileResponse getProfileByEmail(String email) {

        UserProfile userProfile =
                userProfileRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User profile not found"
                                )
                        );

        return convertToResponse(userProfile);
    }

    // ==========================================
    // UPDATE PROFILE
    // ==========================================

    @Override
    public UserProfileResponse updateProfileByEmail(
            String email,
            UpdateProfileRequest request) {

        UserProfile userProfile =
                userProfileRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User profile not found"
                                )
                        );

        userProfile.setName(request.getName());
        userProfile.setEmail(request.getEmail());

        UserProfile updatedProfile =
                userProfileRepository.save(userProfile);

        return convertToResponse(updatedProfile);
    }

    // ==========================================
    // CREATE PROFILE
    // ==========================================

    @Override
    public UserProfileResponse createProfile(
            Long userId,
            String name,
            String email) {

        if (userProfileRepository.existsByUserId(userId)) {
            throw new RuntimeException(
                    "Profile already exists for this user"
            );
        }

        if (userProfileRepository.existsByEmail(email)) {
            throw new RuntimeException(
                    "Profile already exists for this email"
            );
        }

        UserProfile userProfile = UserProfile.builder()
                .userId(userId)
                .name(name)
                .email(email)
                .build();

        UserProfile savedProfile =
                userProfileRepository.save(userProfile);

        return convertToResponse(savedProfile);
    }

    // ==========================================
    // CONVERT ENTITY TO RESPONSE
    // ==========================================

    private UserProfileResponse convertToResponse(
            UserProfile userProfile) {

        return new UserProfileResponse(
                userProfile.getId(),
                userProfile.getUserId(),
                userProfile.getName(),
                userProfile.getEmail()
        );
    }
}
