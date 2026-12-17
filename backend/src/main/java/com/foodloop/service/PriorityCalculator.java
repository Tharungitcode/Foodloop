package com.foodloop.service;

import com.foodloop.entity.Priority;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Rule-based food priority, based on the time left until the deadline:
 *   30 minutes or less -> CRITICAL
 *   up to 1 hour       -> HIGH
 *   up to 3 hours      -> MEDIUM
 *   more than 3 hours  -> NORMAL
 * An already-expired donation also counts as CRITICAL (the response has a
 * separate "expired" flag so the frontend can show an EXPIRED badge).
 */
public final class PriorityCalculator {

    private PriorityCalculator() {
    }

    public static Priority calculate(LocalDateTime deadline, LocalDateTime now) {
        Duration timeLeft = Duration.between(now, deadline);

        if (timeLeft.compareTo(Duration.ofMinutes(30)) <= 0) {
            return Priority.CRITICAL;
        }
        if (timeLeft.compareTo(Duration.ofHours(1)) <= 0) {
            return Priority.HIGH;
        }
        if (timeLeft.compareTo(Duration.ofHours(3)) <= 0) {
            return Priority.MEDIUM;
        }
        return Priority.NORMAL;
    }
}
