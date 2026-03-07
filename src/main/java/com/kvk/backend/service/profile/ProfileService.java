package com.kvk.backend.service.profile;

import com.kvk.backend.model.profile.ContractorProfile;
import com.kvk.backend.repository.profile.ContractorProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ContractorProfileRepository profileRepository;

    public Optional<ContractorProfile> getProfileByUserId(UUID userId) {
        return profileRepository.findByUser_Id(userId);
    }
}
