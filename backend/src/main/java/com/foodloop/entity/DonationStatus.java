package com.foodloop.entity;

/**
 * Donation status is now a CALCULATED ROLLUP across its quantity and its
 * requests (see DonationStatusCalculator) rather than a value moved by hand:
 *   AVAILABLE          - remainingQuantity == quantity (nothing claimed yet)
 *   PARTIALLY_CLAIMED  - 0 < remainingQuantity < quantity (some claimed, rest still requestable)
 *   FULLY_CLAIMED      - remainingQuantity == 0, but not every request is COMPLETED yet
 *   COMPLETED          - remainingQuantity == 0 and every active request is COMPLETED
 */
public enum DonationStatus {
    AVAILABLE, PARTIALLY_CLAIMED, FULLY_CLAIMED, COMPLETED
}
