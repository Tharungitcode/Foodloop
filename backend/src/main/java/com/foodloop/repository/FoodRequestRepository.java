package com.foodloop.repository;

import com.foodloop.entity.FoodRequest;
import com.foodloop.entity.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodRequestRepository extends JpaRepository<FoodRequest, Long> {

    // Used to block duplicate requests from the same NGO.
    boolean existsByDonationIdAndNgoId(Long donationId, Long ngoId);

    // An NGO's own requests, newest first.
    List<FoodRequest> findByNgoIdOrderByRequestedAtDesc(Long ngoId);

    // All requests made for a donor's donations, newest first.
    List<FoodRequest> findByDonationDonorIdOrderByRequestedAtDesc(Long donorId);

    List<FoodRequest> findByDonationId(Long donationId);

    long countByDonationDonorIdAndRequestStatus(Long donorId, RequestStatus status);

    long countByRequestStatus(RequestStatus status);
}
