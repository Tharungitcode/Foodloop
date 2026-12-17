package com.foodloop.service;

import com.foodloop.entity.Donation;
import com.foodloop.entity.DonationStatus;
import com.foodloop.entity.FoodRequest;
import com.foodloop.entity.RequestStatus;

/**
 * Works out a donation's overall status from its remaining quantity and
 * the status of its requests. Call recompute() after ANY change that
 * touches a donation's quantity or one of its requests (create, reject,
 * collect, complete) - donation.status is never set by hand elsewhere.
 */
public final class DonationStatusCalculator {

    private DonationStatusCalculator() {
    }

    public static void recompute(Donation donation) {
        if (donation.getRemainingQuantity() == donation.getQuantity()) {
            donation.setStatus(DonationStatus.AVAILABLE);
            return;
        }
        if (donation.getRemainingQuantity() > 0) {
            donation.setStatus(DonationStatus.PARTIALLY_CLAIMED);
            return;
        }

        // remainingQuantity == 0: every portion has been claimed by some request.
        // COMPLETED only once every non-rejected request has itself been
        // confirmed COMPLETED by the donor; otherwise some handover is still in progress.
        boolean allActiveRequestsCompleted = donation.getRequests().stream()
                .filter(r -> r.getRequestStatus() != RequestStatus.REJECTED)
                .allMatch(r -> r.getRequestStatus() == RequestStatus.COMPLETED);

        donation.setStatus(allActiveRequestsCompleted ? DonationStatus.COMPLETED : DonationStatus.FULLY_CLAIMED);
    }
}
