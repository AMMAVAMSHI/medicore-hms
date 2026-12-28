package com.medicore.hms.dto;

import com.medicore.hms.entity.LeaveStatus;
import java.time.LocalDate;

public record LeaveView(Long id, Long doctorId, String doctorName, String department,
                        LocalDate startDate, LocalDate endDate, long days, String reason,
                        LeaveStatus status, String adminNote, long affectedAppointments) {
}
