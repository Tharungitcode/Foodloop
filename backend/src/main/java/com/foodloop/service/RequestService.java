package com.foodloop.service;

import com.foodloop.config.ApiException;
import com.foodloop.config.AuthUser;
import com.foodloop.dto.CreateRequestDto;
import com.foodloop.dto.RequestResponse;
import com.foodloop.entity.CollectionHistory;
import com.foodloop.entity.CollectionStatus;
import com.foodloop.entity.Donation;
import com.foodloop.entity.FoodRequest;
import com.foodloop.entity.RequestStatus;
import com.foodloop.entity.User;
import com.foodloop.repository.CollectionHistoryRepository;
import com.foodloop.repository.DonationRepository;
import com.foodloop.repository.FoodRequestRepository;
import com.foodloop.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Business rules for NGO requests, now supporting PARTIAL-QUANTITY
 * fulfillment: several NGOs can each claim part of the same donation.
 * Quantity is reserved the instant a request is created (not just when
 * approved) and released back if that request is rejected.
 */
@Service
public class RequestService {

    private final FoodRequestRepository requestRepository;
    private final DonationRepository donationRepository;
    private final UserRepository userRepository;
    private final CollectionHistoryRepository collectionHistoryRepository;

    public RequestService(FoodRequestRepository requestRepository,
                          DonationRepository donationRepository,
                          UserRepository userRepository,
                          CollectionHistoryRepository collectionHistoryRepository) {
        this.requestRepository = requestRepository;
        this.donationRepository = donationRepository;
        this.userRepository = userRepository;
        this.collectionHistoryRepository = collectionHistoryRepository;
    }

    /** NGO asks for a portion of a donation. Reserves that quantity immediately. */
    @Transactional
    public RequestResponse create(CreateRequestDto dto, AuthUser authUser) {
        Donation donation = donationRepository.findById(dto.donationId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Donation not found."));
        User ngo = userRepository.findById(authUser.id())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User account no longer exists."));

        if (requestRepository.existsByDonationIdAndNgoId(donation.getId(), ngo.getId())) {
            throw new ApiException(HttpStatus.CONFLICT, "You have already requested this donation.");
        }
        if (donation.getExpiryOrCollectionDeadline().isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.CONFLICT, "This donation has expired.");
        }
        if (donation.getRemainingQuantity() <= 0) {
            throw new ApiException(HttpStatus.CONFLICT, "This donation has already been fully claimed.");
        }
        if (dto.requestedQuantity() > donation.getRemainingQuantity()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Only " + donation.getRemainingQuantity() + " portions are still unclaimed.");
        }

        FoodRequest request = new FoodRequest();
        request.setDonation(donation);
        request.setNgo(ngo);
        request.setRequestedQuantity(dto.requestedQuantity());
        requestRepository.save(request);

        // Reserve the quantity now, so a second NGO sees an accurate remaining amount.
        donation.setRemainingQuantity(donation.getRemainingQuantity() - dto.requestedQuantity());
        DonationStatusCalculator.recompute(donation);
        donationRepository.save(donation);

        return toResponse(request);
    }

    @Transactional(readOnly = true)
    public List<RequestResponse> list(AuthUser authUser) {
        List<FoodRequest> requests = switch (authUser.role()) {
            case NGO -> requestRepository.findByNgoIdOrderByRequestedAtDesc(authUser.id());
            case DONOR -> requestRepository.findByDonationDonorIdOrderByRequestedAtDesc(authUser.id());
            case ADMIN -> requestRepository.findAll(Sort.by(Sort.Direction.DESC, "requestedAt"));
        };
        return requests.stream().map(this::toResponse).toList();
    }

    /** Donor approves. Request: PENDING -> APPROVED. The quantity was already reserved at creation. */
    @Transactional
    public RequestResponse approve(Long requestId, AuthUser authUser) {
        FoodRequest request = findOrThrow(requestId);
        requireDonationOwner(request, authUser);

        StatusWorkflow.moveRequest(request, RequestStatus.APPROVED);
        requestRepository.save(request);

        DonationStatusCalculator.recompute(request.getDonation());
        donationRepository.save(request.getDonation());
        return toResponse(request);
    }

    /** Donor rejects. Request: PENDING -> REJECTED. Its reserved quantity is released back. */
    @Transactional
    public RequestResponse reject(Long requestId, AuthUser authUser) {
        FoodRequest request = findOrThrow(requestId);
        requireDonationOwner(request, authUser);

        StatusWorkflow.moveRequest(request, RequestStatus.REJECTED);
        requestRepository.save(request);

        Donation donation = request.getDonation();
        donation.setRemainingQuantity(donation.getRemainingQuantity() + request.getRequestedQuantity());
        DonationStatusCalculator.recompute(donation);
        donationRepository.save(donation);

        return toResponse(request);
    }

    /** NGO marks their portion as collected. Request: APPROVED -> COLLECTED. */
    @Transactional
    public RequestResponse collect(Long requestId, AuthUser authUser) {
        FoodRequest request = findOrThrow(requestId);
        requireNgoOwner(request, authUser);

        StatusWorkflow.moveRequest(request, RequestStatus.COLLECTED);
        requestRepository.save(request);

        CollectionHistory history = new CollectionHistory();
        history.setRequest(request);
        history.setCollectionDate(LocalDateTime.now());
        history.setCollectionStatus(CollectionStatus.COLLECTED);
        collectionHistoryRepository.save(history);

        DonationStatusCalculator.recompute(request.getDonation());
        donationRepository.save(request.getDonation());
        return toResponse(request);
    }

    /** Donor confirms the handover for THIS request. Request: COLLECTED -> COMPLETED. */
    @Transactional
    public RequestResponse complete(Long requestId, AuthUser authUser) {
        FoodRequest request = findOrThrow(requestId);
        requireDonationOwner(request, authUser);

        StatusWorkflow.moveRequest(request, RequestStatus.COMPLETED);
        requestRepository.save(request);

        collectionHistoryRepository.findByRequestId(request.getId()).ifPresent(history -> {
            history.setCollectionStatus(CollectionStatus.COMPLETED);
            collectionHistoryRepository.save(history);
        });

        // Only now does the donation itself possibly become fully COMPLETED -
        // i.e. once every request sharing it has been confirmed.
        DonationStatusCalculator.recompute(request.getDonation());
        donationRepository.save(request.getDonation());
        return toResponse(request);
    }

    // ---------------- helpers ----------------

    private FoodRequest findOrThrow(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Request not found."));
    }

    private void requireDonationOwner(FoodRequest request, AuthUser authUser) {
        if (!request.getDonation().getDonor().getId().equals(authUser.id())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This request is not for one of your donations.");
        }
    }

    private void requireNgoOwner(FoodRequest request, AuthUser authUser) {
        if (!request.getNgo().getId().equals(authUser.id())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This is not your request.");
        }
    }

    private RequestResponse toResponse(FoodRequest r) {
        Donation d = r.getDonation();
        boolean showDonorPhone = r.getRequestStatus() == RequestStatus.APPROVED
                || r.getRequestStatus() == RequestStatus.COLLECTED
                || r.getRequestStatus() == RequestStatus.COMPLETED;

        return new RequestResponse(
                r.getId(),
                d.getId(),
                d.getFoodName(),
                d.getLocation(),
                d.getExpiryOrCollectionDeadline(),
                d.getStatus(),
                r.getRequestedQuantity(),
                r.getRequestStatus(),
                r.getRequestedAt(),
                d.getDonor().getName(),
                showDonorPhone ? d.getDonor().getPhone() : null,
                r.getNgo().getName(),
                r.getNgo().getPhone());
    }
}
