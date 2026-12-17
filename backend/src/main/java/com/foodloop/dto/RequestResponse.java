package com.foodloop.dto;

import com.foodloop.entity.DonationStatus;
import com.foodloop.entity.RequestStatus;

import java.time.LocalDateTime;

/**
 * A food request as shown to the frontend.
 * donorPhone is only filled once the request is APPROVED (or later).
 */
public record RequestResponse(
        Long id,
        Long donationId,
        String foodName,
        String location,
        LocalDateTime expiryOrCollectionDeadline,
        DonationStatus donationStatus,
        int requestedQuantity,
        RequestStatus requestStatus,
        LocalDateTime requestedAt,
        String donorName,
        String donorPhone,
        String ngoName,
        String ngoPhone
) {
}
