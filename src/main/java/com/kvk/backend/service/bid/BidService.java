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
import com.kvk.backend.auth.model.role.Role;
import com.kvk.backend.auth.model.user.User;
import com.kvk.backend.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BidService {
        private final BidRepository bidRepository;
        private final ProjectRepository projectRepository;
        private final UserRepository userRepository;

        @Transactional
        public BidResponseDto submitBid(UUID projectId, BidCreateRequestDto dto, UUID contractorId) {
                Project project = projectRepository.findById(projectId)
                                .orElseThrow(() -> new RuntimeException("Project not found"));

                if (project.getStatus() != ProjectStatus.BIDDING) {
                        throw new RuntimeException("Project is not accepting bids");
                }

                boolean alreadyActive = bidRepository.existsByProject_IdAndContractor_IdAndStatusIn(
                                projectId, contractorId, List.of(BidStatus.PENDING, BidStatus.COUNTERED));
                if (alreadyActive) {
                        throw new RuntimeException("You already have an active bid on this project");
                }

                User contractor = userRepository.findById(contractorId)
                                .orElseThrow(() -> new RuntimeException("Contractor not found"));

                Bid bid = Bid.builder()
                                .project(project)
                                .contractor(contractor)
                                .amount(dto.getAmount())
                                .message(dto.getMessage())
                                .round(1)
                                .build();

                Bid saved = bidRepository.save(bid);
                log.info(">>> BidService: Submitted bid {} for project {} by contractor {}",
                    saved.getId(), projectId, contractorId);
                return mapToDto(saved);
        }

        @Transactional(readOnly = true)
        public List<BidResponseDto> getBidsForProject(UUID projectId, UUID customerId) {
                Project project = projectRepository.findById(projectId)
                                .orElseThrow(() -> new RuntimeException("Project not found"));
                if (!project.getClient().getId().equals(customerId)) {
                        throw new AccessDeniedException("Access denied: you are not the owner of this project");
                }
                List<Bid> bids = bidRepository.findByProject_IdOrderByCreatedAtDesc(projectId);
                log.info(">>> BidService: Found {} bids for project {}", bids.size(), projectId);
                return bids.stream().map(this::mapToDto).collect(Collectors.toList());
        }

        @Transactional(readOnly = true)
        public List<BidResponseDto> getBidsForProjectAndContractor(UUID projectId, UUID contractorId) {
                List<Bid> bids = bidRepository.findByProject_IdAndContractor_IdOrderByCreatedAtDesc(projectId, contractorId);
                log.info(">>> BidService: Found {} bids for project {} and contractor {}", bids.size(), projectId, contractorId);
                return bids.stream().map(this::mapToDto).collect(Collectors.toList());
        }

        @Transactional
        public BidResponseDto acceptBid(UUID bidId, UUID customerId) {
                Bid bid = bidRepository.findById(bidId)
                                .orElseThrow(() -> new RuntimeException("Bid not found"));

                Project project = bid.getProject();
                if (!project.getClient().getId().equals(customerId)) {
                        throw new AccessDeniedException("Access denied: you are not the owner of this project");
                }

                if (project.getStatus() != ProjectStatus.BIDDING) {
                        throw new RuntimeException("Cannot accept bid: project is not in BIDDING status (current status: " + project.getStatus() + ")");
                }

                if (project.getContractor() != null) {
                        throw new RuntimeException("Cannot accept bid: project already has an assigned contractor");
                }

                // Accept this bid
                bid.setStatus(BidStatus.ACCEPTED);

                // Update project
                project.setContractor(bid.getContractor());
                project.setStatus(ProjectStatus.AGREED);

                // Auto-assign the least-loaded supervisor
                List<User> supervisors = userRepository.findByUserRole_Role(Role.SUPERVISOR);
                if (!supervisors.isEmpty()) {
                        User assignedSupervisor = supervisors.stream()
                                        .min(Comparator.comparingLong(s -> projectRepository.countBySupervisor_Id(s.getId())))
                                        .orElse(supervisors.get(0));
                        project.setSupervisor(assignedSupervisor);
                        log.info(">>> BidService: Auto-assigned supervisor {} to project {}", assignedSupervisor.getId(),
                                        project.getId());
                } else {
                        log.warn(">>> BidService: No supervisors available to auto-assign to project {}", project.getId());
                }

                projectRepository.save(project);

                // Auto-reject all other PENDING or COUNTERED bids for this project
                List<Bid> otherBids = bidRepository.findByProject_Id(project.getId());
                for (Bid other : otherBids) {
                        if (!other.getId().equals(bidId) && 
                            (other.getStatus() == BidStatus.PENDING || other.getStatus() == BidStatus.COUNTERED)) {
                                other.setStatus(BidStatus.REJECTED);
                                bidRepository.save(other);
                        }
                }

                return mapToDto(bidRepository.save(bid));
        }

        @Transactional
        public BidResponseDto contractorAcceptCounter(UUID bidId, UUID contractorId) {
                Bid bid = bidRepository.findById(bidId)
                                .orElseThrow(() -> new RuntimeException("Bid not found"));

                if (!bid.getContractor().getId().equals(contractorId)) {
                        throw new AccessDeniedException("Access denied: you are not the contractor for this bid");
                }
                if (bid.getStatus() != BidStatus.COUNTERED) {
                        throw new RuntimeException("No pending counter-offer to accept");
                }

                bid.setStatus(BidStatus.ACCEPTED);

                Project project = bid.getProject();
                project.setContractor(bid.getContractor());
                project.setStatus(ProjectStatus.AGREED);

                // Auto-assign the least-loaded supervisor
                List<User> supervisors = userRepository.findByUserRole_Role(Role.SUPERVISOR);
                if (!supervisors.isEmpty()) {
                        User assignedSupervisor = supervisors.stream()
                                .min(Comparator.comparingLong(s -> projectRepository.countBySupervisor_Id(s.getId())))
                                .orElse(supervisors.get(0));
                        project.setSupervisor(assignedSupervisor);
                        log.info(">>> BidService: Auto-assigned supervisor {} to project {}", assignedSupervisor.getId(), project.getId());
                }

                projectRepository.save(project);
                return mapToDto(bidRepository.save(bid));
        }

        @Transactional
        public BidResponseDto rejectBid(UUID bidId, UUID customerId) {
                Bid bid = bidRepository.findById(bidId)
                                .orElseThrow(() -> new RuntimeException("Bid not found"));

                if (!bid.getProject().getClient().getId().equals(customerId)) {
                        throw new AccessDeniedException("Access denied: you are not the owner of this project");
                }

                if (bid.getStatus() != BidStatus.PENDING && bid.getStatus() != BidStatus.COUNTERED) {
                        throw new RuntimeException("Cannot reject bid: current status is " + bid.getStatus() + 
                            ". Only PENDING or COUNTERED bids can be rejected.");
                }

                bid.setStatus(BidStatus.REJECTED);
                return mapToDto(bidRepository.save(bid));
        }

        @Transactional
        public BidResponseDto counterBid(UUID parentBidId, BidCounterRequestDto dto, UUID senderId) {
                Bid parentBid = bidRepository.findById(parentBidId)
                                .orElseThrow(() -> new RuntimeException("Parent bid not found"));

                // Only the contractor who owns the bid or the project's customer may counter
                boolean isContractor = parentBid.getContractor().getId().equals(senderId);
                boolean isCustomer = parentBid.getProject().getClient().getId().equals(senderId);
                if (!isContractor && !isCustomer) {
                        throw new AccessDeniedException("You are not a party to this bid");
                }

                // Parent bid must still be in a counterable state
                if (parentBid.getStatus() != BidStatus.PENDING && parentBid.getStatus() != BidStatus.COUNTERED) {
                        throw new RuntimeException("This bid can no longer be countered");
                }

                int nextRound = parentBid.getRound() + 1;
                if (nextRound > 3) {
                        throw new RuntimeException("Maximum of 3 bid rounds reached limit.");
                }

                parentBid.setStatus(BidStatus.COUNTERED);
                bidRepository.save(parentBid);

                User sender = userRepository.findById(senderId)
                                .orElseThrow(() -> new RuntimeException("Sender not found"));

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

        /**
         * Recursively walks the counter-bid chain to find the deepest (most recent) bid.
         * E.g. Round1 → Round2 (customer counter) → Round3 (contractor counter) returns Round3.
         */
        private Bid findLatestInChain(Bid bid) {
                return bidRepository.findFirstByParentBid_IdOrderByCreatedAtDesc(bid.getId())
                                .map(this::findLatestInChain)
                                .orElse(bid);
        }

        private BidResponseDto mapToDto(Bid bid) {
                Double latestCounterAmount = null;
                String latestCounterMessage = null;
                UUID latestCounterContractorId = null;

                if (bid.getStatus() == BidStatus.COUNTERED) {
                        // Walk the full chain so Round1 correctly reflects Round3's amount
                        Bid latest = findLatestInChain(bid);
                        if (latest != bid) {
                                latestCounterAmount = latest.getAmount();
                                latestCounterMessage = latest.getMessage();
                                latestCounterContractorId = latest.getContractor().getId();
                        }
                }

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
                                .latestCounterAmount(latestCounterAmount)
                                .latestCounterMessage(latestCounterMessage)
                                .latestCounterContractorId(latestCounterContractorId)
                                .build();
        }
}
