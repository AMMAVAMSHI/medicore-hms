package com.medicore.hms.service;

import com.medicore.hms.exception.RuleViolation;
import com.medicore.hms.util.DateRange;
import java.time.LocalDate;
import java.util.List;

/** Leave limits. Plain Java so it can be unit tested without Spring. */
public record LeavePolicy(int annualAllowance, int maxConsecutiveDays, int maxDoctorsAwayPerDepartment) {

    /**
     * @param existing the doctor's own pending and approved leave (excluding the request being checked)
     */
    public void checkRequest(DateRange requested, LocalDate today, List<DateRange> existing) {
        if (requested.start().isBefore(today)) {
            throw new RuleViolation("Leave cannot start in the past");
        }
        if (requested.days() > maxConsecutiveDays) {
            throw new RuleViolation("A single request can be at most " + maxConsecutiveDays + " days");
        }
        if (existing.stream().anyMatch(requested::overlaps)) {
            throw new RuleViolation("These dates overlap another pending or approved leave");
        }
        for (int year = requested.start().getYear(); year <= requested.end().getYear(); year++) {
            final int y = year;
            long used = existing.stream().mapToLong(r -> r.daysInYear(y)).sum();
            if (used + requested.daysInYear(y) > annualAllowance) {
                throw new RuleViolation("Exceeds the " + annualAllowance + "-day allowance for " + y
                        + " (" + Math.max(0, annualAllowance - used) + " days left)");
            }
        }
    }

    /**
     * @param othersApproved one list per other doctor in the department, holding their approved leave
     */
    public void checkDepartmentCover(DateRange requested, List<List<DateRange>> othersApproved) {
        for (LocalDate day = requested.start(); !day.isAfter(requested.end()); day = day.plusDays(1)) {
            final LocalDate d = day;
            long away = othersApproved.stream()
                    .filter(leaves -> leaves.stream().anyMatch(r -> r.contains(d)))
                    .count();
            if (away >= maxDoctorsAwayPerDepartment) {
                throw new RuleViolation("Department cover limit reached on " + d + ": "
                        + away + " doctor(s) already on leave");
            }
        }
    }
}
