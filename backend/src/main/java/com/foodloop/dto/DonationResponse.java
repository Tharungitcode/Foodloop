package com.foodloop.dto;

import com.foodloop.entity.DonationStatus;
import com.foodloop.entity.Priority;

import java.time.LocalDateTime;

/** A donation as shown to the frontend. Priority and "expired" are calculated live. */
public record DonationResponse(
        Long id,
        String foodName,
        String foodCategory,
        int quantity,
        int remainingQuantity,
        String location,
        LocalDateTime preparedTime,
        LocalDateTime expiryOrCollectionDeadline,
        String description,
        Priority priority,
        DonationStatus status,
        boolean expired,
        Long donorId,
        String donorName
) {
}
