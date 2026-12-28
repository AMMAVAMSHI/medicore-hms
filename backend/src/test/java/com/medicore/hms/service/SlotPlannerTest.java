package com.medicore.hms.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import com.medicore.hms.exception.RuleViolation;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SlotPlannerTest {

    private final LocalDate date = LocalDate.of(2027, 3, 1);
    private final LocalDateTime dayBefore = LocalDateTime.of(2027, 2, 28, 12, 0);

    @Test
    void splitsWindowIntoHalfHourSlots() {
        assertEquals(List.of(LocalTime.of(9, 0), LocalTime.of(9, 30)),
                SlotPlanner.freeSlots(date, LocalTime.of(9, 0), LocalTime.of(10, 0), Set.of(), dayBefore));
    }

    @Test
    void hidesTakenSlots() {
        assertEquals(List.of(LocalTime.of(9, 30)), SlotPlanner.freeSlots(
                date, LocalTime.of(9, 0), LocalTime.of(10, 0), Set.of(LocalTime.of(9, 0)), dayBefore));
    }

    @Test
    void hidesPastSlots() {
        assertEquals(List.of(LocalTime.of(9, 30)), SlotPlanner.freeSlots(
                date, LocalTime.of(9, 0), LocalTime.of(10, 0), Set.of(), date.atTime(9, 10)));
    }

    @Test
    void doesNotWrapPastMidnight() {
        assertEquals(List.of(LocalTime.of(23, 0)), SlotPlanner.freeSlots(
                date, LocalTime.of(23, 0), LocalTime.of(23, 30), Set.of(), dayBefore));
    }

    @Test
    void validatesWindow() {
        assertThrows(RuleViolation.class,
                () -> SlotPlanner.checkWindow(LocalTime.of(10, 0), LocalTime.of(9, 0)));
        assertThrows(RuleViolation.class,
                () -> SlotPlanner.checkWindow(LocalTime.of(9, 15), LocalTime.of(12, 0)));
    }
}
