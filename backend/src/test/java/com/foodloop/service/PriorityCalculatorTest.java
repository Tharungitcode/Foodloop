package com.foodloop.service;

import com.foodloop.entity.Priority;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Checks every threshold of the priority rule, including the exact boundaries. */
class PriorityCalculatorTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 16, 12, 0);

    private Priority after(long minutes) {
        return PriorityCalculator.calculate(NOW.plusMinutes(minutes), NOW);
    }

    @Test
    void thirtyMinutesOrLessIsCritical() {
        assertEquals(Priority.CRITICAL, after(10));
        assertEquals(Priority.CRITICAL, after(30));   // boundary
    }

    @Test
    void alreadyExpiredIsCritical() {
        assertEquals(Priority.CRITICAL, after(-5));
    }

    @Test
    void upToOneHourIsHigh() {
        assertEquals(Priority.HIGH, after(31));
        assertEquals(Priority.HIGH, after(60));       // boundary
    }

    @Test
    void upToThreeHoursIsMedium() {
        assertEquals(Priority.MEDIUM, after(61));
        assertEquals(Priority.MEDIUM, after(180));    // boundary
    }

    @Test
    void moreThanThreeHoursIsNormal() {
        assertEquals(Priority.NORMAL, after(181));
        assertEquals(Priority.NORMAL, after(24 * 60));
    }
}
