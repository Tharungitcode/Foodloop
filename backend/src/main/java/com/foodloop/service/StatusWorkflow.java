package com.foodloop.service;

import com.foodloop.config.ApiException;
import com.foodloop.entity.FoodRequest;
import com.foodloop.entity.RequestStatus;
import org.springframework.http.HttpStatus;

import java.util.Map;
import java.util.Set;

/**
 * The single place that decides which REQUEST status changes are legal.
 * Donation status is no longer moved by hand - it is always recalculated by
 * DonationStatusCalculator from the donation's remaining quantity and the
 * status of its requests, since one donation can now have several
 * concurrent requests (partial-quantity fulfillment).
 *
 * Request: PENDING -> APPROVED -> COLLECTED -> COMPLETED
 *          PENDING -> REJECTED
 */
public final class StatusWorkflow {

    private static final Map<RequestStatus, Set<RequestStatus>> REQUEST_FLOW = Map.of(
            RequestStatus.PENDING, Set.of(RequestStatus.APPROVED, RequestStatus.REJECTED),
            RequestStatus.APPROVED, Set.of(RequestStatus.COLLECTED),
            RequestStatus.COLLECTED, Set.of(RequestStatus.COMPLETED),
            RequestStatus.REJECTED, Set.of(),
            RequestStatus.COMPLETED, Set.of());

    private StatusWorkflow() {
    }

    public static void moveRequest(FoodRequest request, RequestStatus next) {
        if (!REQUEST_FLOW.get(request.getRequestStatus()).contains(next)) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Invalid status change: the request is " + request.getRequestStatus()
                            + " and cannot become " + next + ".");
        }
        request.setRequestStatus(next);
    }
}
