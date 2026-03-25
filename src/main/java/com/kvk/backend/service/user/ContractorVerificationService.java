package com.kvk.backend.service.user;

import com.kvk.backend.auth.model.role.Role;
import com.kvk.backend.auth.model.user.User;
import com.kvk.backend.auth.model.user.UserStatus;
import com.kvk.backend.auth.repository.UserRepository;
import com.kvk.backend.dto.user.ContractorSummaryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContractorVerificationService {

    private final UserRepository userRepository;

    /** Contractors awaiting supervisor approval (email-verified, not yet activated). */
    @Transactional(readOnly = true)
    public List<ContractorSummaryDto> getPendingContractors() {
        return userRepository
                .findByUserRole_RoleAndStatus(Role.CONTRACTOR, UserStatus.VERIFIED)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /** Already-activated contractors. */
    @Transactional(readOnly = true)
    public List<ContractorSummaryDto> getActiveContractors() {
        return userRepository
                .findByUserRole_RoleAndStatus(Role.CONTRACTOR, UserStatus.ACTIVE)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /** Approve: VERIFIED → ACTIVE */
    @Transactional
    public ContractorSummaryDto approveContractor(UUID contractorId) {
        User user = findContractor(contractorId);
        if (user.getStatus() != UserStatus.VERIFIED) {
            throw new RuntimeException("Contractor is not in VERIFIED status");
        }
        user.setStatus(UserStatus.ACTIVE);
        return toDto(userRepository.save(user));
    }

    /** Reject: VERIFIED → PENDING (contractor can fix docs and resubmit). */
    @Transactional
    public ContractorSummaryDto rejectContractor(UUID contractorId) {
        User user = findContractor(contractorId);
        if (user.getStatus() != UserStatus.VERIFIED) {
            throw new RuntimeException("Contractor is not in VERIFIED status");
        }
        user.setStatus(UserStatus.PENDING);
        return toDto(userRepository.save(user));
    }

    private User findContractor(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Role role = user.getUserRole() != null ? user.getUserRole().getRole() : null;
        if (role != Role.CONTRACTOR) {
            throw new RuntimeException("User is not a contractor");
        }
        return user;
    }

    private ContractorSummaryDto toDto(User user) {
        return ContractorSummaryDto.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .avatarUrl(user.getAvatarUrl())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
