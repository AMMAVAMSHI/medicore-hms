package com.medicore.hms.dto;

import jakarta.validation.constraints.NotNull;

public record Decision(@NotNull Boolean approve, String note) {
}
