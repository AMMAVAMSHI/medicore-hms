package com.medicore.hms.dto;

public record Balance(int year, int allowance, long approved, long pending, long remaining,
                      int maxConsecutive) {
}
