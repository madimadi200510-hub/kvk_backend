package com.kvk.backend.service.finance;

import com.kvk.backend.dto.finance.FineCreateRequestDto;
import com.kvk.backend.dto.finance.FineDto;
import com.kvk.backend.model.finance.Fine;
import com.kvk.backend.repository.finance.FineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FineService {

    private final FineRepository fineRepository;

    @Transactional
    public FineDto createFine(UUID supervisorId, FineCreateRequestDto request) {
        Fine fine = Fine.builder()
                .supervisorId(supervisorId)
                .projectId(request.getProjectId() != null ? UUID.fromString(request.getProjectId()) : null)
                .projectName(request.getProjectName())
                .contractorId(request.getContractorId() != null ? UUID.fromString(request.getContractorId()) : null)
                .reason(request.getReason())
                .amount(request.getAmount())
                .build();
        return toDto(fineRepository.save(fine));
    }

    @Transactional(readOnly = true)
    public List<FineDto> getFinesBySupervisor(UUID supervisorId) {
        return fineRepository.findBySupervisorIdOrderByCreatedAtDesc(supervisorId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private FineDto toDto(Fine fine) {
        return FineDto.builder()
                .id(fine.getId())
                .projectId(fine.getProjectId())
                .projectName(fine.getProjectName())
                .contractorId(fine.getContractorId())
                .reason(fine.getReason())
                .amount(fine.getAmount())
                .createdAt(fine.getCreatedAt())
                .build();
    }
}
