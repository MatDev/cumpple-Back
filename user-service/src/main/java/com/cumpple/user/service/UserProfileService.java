package com.cumpple.user.service;

import com.cumpple.user.dto.UserProfileRequest;
import com.cumpple.user.dto.UserProfileResponse;
import com.cumpple.user.entity.UserProfile;
import com.cumpple.user.exception.CoupleException;
import com.cumpple.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;

    @Transactional
    public UserProfileResponse createProfile(UUID userId, UserProfileRequest request) {
        if (userProfileRepository.existsById(userId)) {
            throw new CoupleException("El perfil ya existe");
        }
        UserProfile profile = UserProfile.builder()
                .id(userId)
                .displayName(request.getDisplayName())
                .avatarUrl(request.getAvatarUrl())
                .build();
        return toResponse(userProfileRepository.save(profile));
    }

    public UserProfileResponse getProfile(UUID userId) {
        return userProfileRepository.findById(userId)
                .map(this::toResponse)
                .orElseThrow(() -> new CoupleException("Perfil no encontrado"));
    }

    @Transactional
    public UserProfileResponse updateProfile(UUID userId, UserProfileRequest request) {
        UserProfile profile = userProfileRepository.findById(userId)
                .orElseThrow(() -> new CoupleException("Perfil no encontrado"));
        profile.setDisplayName(request.getDisplayName());
        profile.setAvatarUrl(request.getAvatarUrl());
        return toResponse(userProfileRepository.save(profile));
    }

    private UserProfileResponse toResponse(UserProfile p) {
        return UserProfileResponse.builder()
                .id(p.getId())
                .displayName(p.getDisplayName())
                .avatarUrl(p.getAvatarUrl())
                .coupleId(p.getCouple() != null ? p.getCouple().getId() : null)
                .build();
    }
}
