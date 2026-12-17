package com.foodloop.service;

import com.foodloop.config.ApiException;
import com.foodloop.config.AuthUser;
import com.foodloop.dto.DonationRequest;
import com.foodloop.dto.DonationResponse;
import com.foodloop.entity.Donation;
import com.foodloop.entity.User;
import com.foodloop.repository.DonationRepository;
import com.foodloop.repository.FoodRequestRepository;
import com.foodloop.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Business rules for donations. */
@Service
public class DonationService {

    private final DonationRepository donationRepository;
    private final UserRepository userRepository;
    private final FoodRequestRepository requestRepository;

    public DonationService(DonationRepository donationRepository,
                           UserRepository userRepository,
                           FoodRequestRepository requestRepository) {
        this.donationRepository = donationRepository;
        this.userRepository = userRepository;
        this.requestRepository = requestRepository;
    }

    @Transactional
    public DonationResponse create(DonationRequest request, AuthUser authUser) {
        checkTimes(request);

        User donor = userRepository.findById(authUser.id())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User account no longer exists."));

        Donation donation = new Donation();
        donation.setDonor(donor);
        applyFields(donation, request);
        donation.setRemainingQuantity(donation.getQuantity()); // nothing claimed yet

        return toResponse(donationRepository.save(donation));
    }

    /**
     * What the list contains depends on who is asking:
     *   DONOR -> their own donations (any status)
     *   NGO   -> donations with quantity still left to claim, not expired (optionally filtered by search text)
     *   ADMIN -> every donation
     */
    @Transactional(readOnly = true)
    public List<DonationResponse> list(AuthUser authUser, String search) {
        LocalDateTime now = LocalDateTime.now();

        List<Donation> donations = switch (authUser.role()) {
            case DONOR -> donationRepository.findByDonorIdOrderByIdDesc(authUser.id());
            case NGO -> (search == null || search.isBlank())
                    ? donationRepository.findAvailable(now)
                    : donationRepository.searchAvailable(now, search.trim());
            case ADMIN -> donationRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        };

        return donations.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DonationResponse get(Long id, AuthUser authUser) {
        Donation donation = findOrThrow(id);

        boolean allowed = switch (authUser.role()) {
            case ADMIN -> true;
            case DONOR -> isOwner(donation, authUser);
            case NGO -> donation.getRemainingQuantity() > 0
                    || requestRepository.existsByDonationIdAndNgoId(id, authUser.id());
        };
        if (!allowed) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You cannot view this donation.");
        }
        return toResponse(donation);
    }

    @Transactional
    public DonationResponse update(Long id, DonationRequest request, AuthUser authUser) {
        Donation donation = findOrThrow(id);
        requireOwner(donation, authUser);
        requireEditable(donation);
        checkTimes(request);

        applyFields(donation, request);
        donation.setRemainingQuantity(donation.getQuantity()); // still untouched, so reset to the new total
        return toResponse(donationRepository.save(donation));
    }

    @Transactional
    public void delete(Long id, AuthUser authUser) {
        Donation donation = findOrThrow(id);
        requireOwner(donation, authUser);
        requireEditable(donation);

        donationRepository.delete(donation);
    }

    // ---------------- helpers ----------------

    private Donation findOrThrow(Long id) {
        return donationRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Donation not found."));
    }

    private boolean isOwner(Donation donation, AuthUser authUser) {
        return donation.getDonor().getId().equals(authUser.id());
    }

    private void requireOwner(Donation donation, AuthUser authUser) {
        if (!isOwner(donation, authUser)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This donation belongs to another donor.");
        }
    }

    // Editable only while NOTHING has been claimed yet (no request, even a pending one,
    // has reserved any quantity against it).
    private void requireEditable(Donation donation) {
        if (donation.getRemainingQuantity() != donation.getQuantity()) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This donation already has requests against it and can no longer be edited or removed.");
        }
    }

    private void checkTimes(DonationRequest request) {
        if (!request.expiryOrCollectionDeadline().isAfter(request.preparedTime())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "The collection deadline must be after the prepared time.");
        }
    }

    private void applyFields(Donation donation, DonationRequest request) {
        donation.setFoodName(request.foodName().trim());
        donation.setFoodCategory(request.foodCategory().trim());
        donation.setQuantity(request.quantity());
        donation.setLocation(request.location().trim());
        donation.setPreparedTime(request.preparedTime());
        donation.setExpiryOrCollectionDeadline(request.expiryOrCollectionDeadline());
        donation.setDescription(request.description() == null ? null : request.description().trim());
        donation.setPriority(PriorityCalculator.calculate(request.expiryOrCollectionDeadline(), LocalDateTime.now()));
    }

    public DonationResponse toResponse(Donation d) {
        LocalDateTime now = LocalDateTime.now();
        return new DonationResponse(
                d.getId(),
                d.getFoodName(),
                d.getFoodCategory(),
                d.getQuantity(),
                d.getRemainingQuantity(),
                d.getLocation(),
                d.getPreparedTime(),
                d.getExpiryOrCollectionDeadline(),
                d.getDescription(),
                PriorityCalculator.calculate(d.getExpiryOrCollectionDeadline(), now),
                d.getStatus(),
                d.getExpiryOrCollectionDeadline().isBefore(now),
                d.getDonor().getId(),
                d.getDonor().getName());
    }
}
