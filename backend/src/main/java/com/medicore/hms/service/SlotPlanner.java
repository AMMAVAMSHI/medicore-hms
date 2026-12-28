package com.medicore.hms.service;

import com.medicore.hms.exception.RuleViolation;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Turns a doctor's working window into bookable time slots. */
public final class SlotPlanner {

    public static final int SLOT_MINUTES = 30;

    private SlotPlanner() {
    }

    /** Free slots on a date: inside working hours, not taken and still in the future. */
    public static List<LocalTime> freeSlots(LocalDate date, LocalTime from, LocalTime to,
                                            Set<LocalTime> taken, LocalDateTime now) {
        List<LocalTime> slots = new ArrayList<>();
        // Minute arithmetic avoids LocalTime wrapping past midnight.
        int end = to.toSecondOfDay() / 60;
        for (int m = from.toSecondOfDay() / 60; m + SLOT_MINUTES <= end; m += SLOT_MINUTES) {
            LocalTime slot = LocalTime.of(m / 60, m % 60);
            if (!taken.contains(slot) && date.atTime(slot).isAfter(now)) {
                slots.add(slot);
            }
        }
        return slots;
    }

    public static void checkWindow(LocalTime from, LocalTime to) {
        if (!to.isAfter(from)) {
            throw new RuleViolation("Working hours must end after they start");
        }
        if (from.getMinute() % SLOT_MINUTES != 0 || to.getMinute() % SLOT_MINUTES != 0) {
            throw new RuleViolation("Working hours must be on the hour or half hour");
        }
    }
}
