package com.contractoros.modules.labour.entity;

public enum AttendanceType {
    FULL_DAY,
    HALF_DAY,
    ABSENT;

    public double wageMultiplier() {
        return switch (this) {
            case FULL_DAY -> 1.0;
            case HALF_DAY -> 0.5;
            case ABSENT -> 0.0;
        };
    }
}
