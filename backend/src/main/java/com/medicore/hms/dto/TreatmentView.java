package com.medicore.hms.dto;

import java.math.BigDecimal;

public record TreatmentView(Long id, String name, String description, BigDecimal price,
                            Long departmentId, String department) {
}
