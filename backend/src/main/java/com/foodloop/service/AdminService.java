package com.foodloop.service;

import com.foodloop.dto.UserResponse;
import com.foodloop.entity.Donation;
import com.foodloop.entity.DonationStatus;
import com.foodloop.entity.FoodRequest;
import com.foodloop.entity.RequestStatus;
import com.foodloop.entity.Role;
import com.foodloop.entity.User;
import com.foodloop.repository.DonationRepository;
import com.foodloop.repository.FoodRequestRepository;
import com.foodloop.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

/** Platform-wide statistics and the user list, for the admin dashboard. */
@Service
public class AdminService {

    private final UserRepository userRepository;
    private final DonationRepository donationRepository;
    private final FoodRequestRepository requestRepository;

    public AdminService(UserRepository userRepository,
                        DonationRepository donationRepository,
                        FoodRequestRepository requestRepository) {
        this.userRepository = userRepository;
        this.donationRepository = donationRepository;
        this.requestRepository = requestRepository;
    }

    /**
     * Numbers shown as cards at the top of the admin page.
     *
     * Donation status is now a calculated rollup (see DonationStatusCalculator),
     * with AVAILABLE/PARTIALLY_CLAIMED/FULLY_CLAIMED/COMPLETED replacing the old
     * single-request AVAILABLE/REQUESTED/APPROVED/COLLECTED/COMPLETED flow, so
     * these counts are computed in-memory from the already-loaded lists rather
     * than through per-status repository count methods.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> summary() {
        LocalDateTime now = LocalDateTime.now();
        List<Donation> donations = donationRepository.findAll();
        List<FoodRequest> requests = requestRepository.findAll();

        // Still has unclaimed portions and the deadline hasn't passed.
        long availableNow = donations.stream()
                .filter(d -> d.getRemainingQuantity() > 0 && !d.getExpiryOrCollectionDeadline().isBefore(now))
                .count();

        // Some or all of the quantity has been claimed, but not every request
        // against it has been confirmed complete yet.
        long inProgress = donations.stream()
                .filter(d -> d.getStatus() == DonationStatus.PARTIALLY_CLAIMED
                        || d.getStatus() == DonationStatus.FULLY_CLAIMED)
                .count();

        long completed = donations.stream()
                .filter(d -> d.getStatus() == DonationStatus.COMPLETED)
                .count();

        // Still has unclaimed portions, but the deadline has now passed -
        // food that nobody collected in time.
        long expired = donations.stream()
                .filter(d -> d.getRemainingQuantity() > 0 && d.getExpiryOrCollectionDeadline().isBefore(now))
                .count();

        // Donations where at least one portion has been claimed by some NGO
        // (a direct look at the new partial-quantity feature).
        long partiallyClaimed = donations.stream()
                .filter(d -> d.getStatus() == DonationStatus.PARTIALLY_CLAIMED)
                .count();

        long pendingRequests = requestRepository.countByRequestStatus(RequestStatus.PENDING);

        // Portions actually picked up: a request stays "collected" in spirit
        // even after the donor later confirms it (COLLECTED -> COMPLETED), so
        // both statuses count here - counting only COLLECTED would under-count
        // every request the donor has already confirmed.
        int portionsCollected = requests.stream()
                .filter(r -> r.getRequestStatus() == RequestStatus.COLLECTED
                        || r.getRequestStatus() == RequestStatus.COMPLETED)
                .mapToInt(FoodRequest::getRequestedQuantity)
                .sum();

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("Donors", userRepository.countByRole(Role.DONOR));
        summary.put("NGOs", userRepository.countByRole(Role.NGO));
        summary.put("Total donations", donations.size());
        summary.put("Available now", availableNow);
        summary.put("Partially claimed", partiallyClaimed);
        summary.put("In progress", inProgress);
        summary.put("Completed", completed);
        summary.put("Expired uncollected", expired);
        summary.put("Pending requests", pendingRequests);
        summary.put("Portions collected", portionsCollected);
        return summary;
    }

    /** All users, without passwords (UserResponse has no password field). */
    @Transactional(readOnly = true)
    public List<UserResponse> users() {
        return userRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(this::toResponse)
                .toList();
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getPhone());
    }
}
