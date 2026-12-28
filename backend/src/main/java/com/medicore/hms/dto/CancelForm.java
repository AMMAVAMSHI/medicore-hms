package com.medicore.hms.dto;

import jakarta.validation.constraints.Size;

public record CancelForm(@Size(max = 250) String note) {
}
