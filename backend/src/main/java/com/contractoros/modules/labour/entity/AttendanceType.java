package com.contractoros.modules.labour.entity;

public enum AttendanceType {
    FULL_DAY,
    HALF_DAY,
    ABSENT,
    PAID_DAY;

    public boolean requiresSite() {
        return this == FULL_DAY || this == HALF_DAY;
    }

    public double wageMultiplier() {
        return switch (this) {
            case FULL_DAY, PAID_DAY -> 1.0;
            case HALF_DAY -> 0.5;
            case ABSENT -> 0.0;
        };
    }
}
