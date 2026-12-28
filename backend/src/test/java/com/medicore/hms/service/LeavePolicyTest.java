package com.medicore.hms.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import com.medicore.hms.exception.RuleViolation;
import com.medicore.hms.util.DateRange;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class LeavePolicyTest {

    private final LeavePolicy policy = new LeavePolicy(20, 10, 1);
    private final LocalDate today = LocalDate.of(2027, 3, 1);

    private static DateRange range(String from, String to) {
        return new DateRange(LocalDate.parse(from), LocalDate.parse(to));
    }

    @Test
    void acceptsRequestWithinLimits() {
        assertDoesNotThrow(() -> policy.checkRequest(range("2027-03-05", "2027-03-07"), today, List.of()));
    }

    @Test
    void rejectsPastStart() {
        assertThrows(RuleViolation.class,
                () -> policy.checkRequest(range("2027-02-27", "2027-03-02"), today, List.of()));
    }

    @Test
    void rejectsTooManyConsecutiveDays() {
        assertThrows(RuleViolation.class,
                () -> policy.checkRequest(range("2027-03-05", "2027-03-15"), today, List.of()));
    }

    @Test
    void rejectsOverlap() {
        assertThrows(RuleViolation.class, () -> policy.checkRequest(
                range("2027-03-07", "2027-03-09"), today, List.of(range("2027-03-05", "2027-03-07"))));
    }

    @Test
    void enforcesAnnualAllowance() {
        var existing = List.of(range("2027-04-01", "2027-04-10"), range("2027-05-01", "2027-05-08"));
        assertDoesNotThrow(() -> policy.checkRequest(range("2027-06-01", "2027-06-02"), today, existing));
        assertThrows(RuleViolation.class,
                () -> policy.checkRequest(range("2027-06-01", "2027-06-03"), today, existing));
    }

    @Test
    void countsDaysSeparatelyAcrossNewYear() {
        DateRange newYear = range("2027-12-30", "2028-01-02");
        assertEquals(2, newYear.daysInYear(2027));
        assertEquals(2, newYear.daysInYear(2028));
    }

    @Test
    void keepsDepartmentCovered() {
        var colleague = List.of(List.of(range("2027-03-06", "2027-03-06")));
        assertThrows(RuleViolation.class,
                () -> policy.checkDepartmentCover(range("2027-03-05", "2027-03-07"), colleague));
        assertDoesNotThrow(() -> policy.checkDepartmentCover(range("2027-03-08", "2027-03-09"), colleague));
    }

    @Test
    void rejectsInvertedRange() {
        assertThrows(RuleViolation.class, () -> range("2027-03-05", "2027-03-04"));
    }
}
