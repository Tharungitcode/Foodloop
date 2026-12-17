package com.foodloop.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Data sent by an NGO when requesting a donation. */
public record CreateRequestDto(

        @NotNull(message = "Donation id is required")
        Long donationId,

        @NotNull(message = "Requested quantity is required")
        @Min(value = 1, message = "Requested quantity must be at least 1")
        Integer requestedQuantity
) {
}
