package com.foodloop.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/** Data sent by the donor when adding or editing a donation. */
public record DonationRequest(

        @NotBlank(message = "Food name is required")
        @Size(max = 150, message = "Food name is too long")
        String foodName,

        @NotBlank(message = "Food category is required")
        @Size(max = 60, message = "Food category is too long")
        String foodCategory,

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        Integer quantity,

        @NotBlank(message = "Location is required")
        @Size(max = 255, message = "Location is too long")
        String location,

        @NotNull(message = "Prepared time is required")
        LocalDateTime preparedTime,

        @NotNull(message = "Collection deadline is required")
        @Future(message = "Collection deadline must be in the future")
        LocalDateTime expiryOrCollectionDeadline,

        @Size(max = 500, message = "Description must be 500 characters or less")
        String description
) {
}
