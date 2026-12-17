package com.foodloop.entity;

/**
 * Status of one NGO's request for a (portion of a) donation.
 *   PENDING -> APPROVED -> COLLECTED -> COMPLETED
 *   PENDING -> REJECTED
 */
public enum RequestStatus {
    PENDING, APPROVED, REJECTED, COLLECTED, COMPLETED
}
