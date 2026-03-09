package com.kvk.backend.service.bid;

import com.kvk.backend.dto.bid.BidCounterRequestDto;
import com.kvk.backend.dto.bid.BidCreateRequestDto;
import com.kvk.backend.dto.bid.BidResponseDto;
import com.kvk.backend.model.bid.Bid;
import com.kvk.backend.model.bid.BidStatus;
import com.kvk.backend.repository.bid.BidRepository;
import com.kvk.backend.model.project.Project;
import com.kvk.backend.model.project.ProjectStatus;
import com.kvk.backend.repository.project.ProjectRepository;
import com.kvk.backend.auth.model.user.User;
import com.kvk.backend.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BidService {
        private final BidRepository bidRepository;
        private final ProjectRepository projectRepository;
        private final UserRepository userRepository;

        @Transactional
        public BidResponseDto submitBid(UUID projectId, BidCreateRequestDto dto, UUID contractorId) {
                Project project = projectRepository.findById(projectId)
                                .orElseThrow(() -> new RuntimeException("Project not found"));
                User contractor = userRepository.findById(contractorId)
                                .orElseThrow(() -> new RuntimeException("Contractor not found"));

                Bid bid = Bid.builder()
                                .project(project)
                                .contractor(contractor)
                                .amount(dto.getAmount())
                                .message(dto.getMessage())
                                .round(1)
                                .build();

                return mapToDto(bidRepository.save(bid));
        }

        @Transactional(readOnly = true)
        public List<BidResponseDto> getBidsForProject(UUID projectId) {
                return bidRepository.findByProject_IdOrderByCreatedAtDesc(projectId)
                                .stream().map(this::mapToDto).collect(Collectors.toList());
        }

        @Transactional
        public BidResponseDto acceptBid(UUID bidId) {
                Bid bid = bidRepository.findById(bidId)
                                .orElseThrow(() -> new RuntimeException("Bid not found"));

                bid.setStatus(BidStatus.ACCEPTED);

                Project project = bid.getProject();
                project.setContractor(bid.getContractor());
                project.setStatus(ProjectStatus.AGREED);
                projectRepository.save(project);

                return mapToDto(bidRepository.save(bid));
        }

        @Transactional
        public BidResponseDto rejectBid(UUID bidId) {
                Bid bid = bidRepository.findById(bidId)
                                .orElseThrow(() -> new RuntimeException("Bid not found"));
                bid.setStatus(BidStatus.REJECTED);
                return mapToDto(bidRepository.save(bid));
        }

        @Transactional
        public BidResponseDto counterBid(UUID parentBidId, BidCounterRequestDto dto, UUID senderId) {
                Bid parentBid = bidRepository.findById(parentBidId)
                                .orElseThrow(() -> new RuntimeException("Parent bid not found"));

                parentBid.setStatus(BidStatus.COUNTERED);
                bidRepository.save(parentBid);

                User sender = userRepository.findById(senderId)
                                .orElseThrow(() -> new RuntimeException("Sender not found"));

                int nextRound = parentBid.getRound() + 1;
                if (nextRound > 3) {
                        throw new RuntimeException("Maximum of 3 bid rounds reached limit.");
                }

                Bid counter = Bid.builder()
                                .project(parentBid.getProject())
                                .contractor(sender)
                                .amount(dto.getNewAmount())
                                .message(dto.getMessage())
                                .round(nextRound)
                                .parentBid(parentBid)
                                .build();

                return mapToDto(bidRepository.save(counter));
        }

        private BidResponseDto mapToDto(Bid bid) {
                return BidResponseDto.builder()
                                .id(bid.getId())
                                .projectId(bid.getProject().getId())
                                .contractorId(bid.getContractor().getId())
                                .contractorName(bid.getContractor().getFullName())
                                .contractorPhoto(bid.getContractor().getAvatarUrl())
                                .amount(bid.getAmount())
                                .message(bid.getMessage())
                                .status(bid.getStatus())
                                .round(bid.getRound())
                                .parentBidId(bid.getParentBid() != null ? bid.getParentBid().getId() : null)
                                .createdAt(bid.getCreatedAt())
                                .build();
        }
}
