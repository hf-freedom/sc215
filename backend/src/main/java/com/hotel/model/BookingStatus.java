package com.hotel.model;

public enum BookingStatus {
    LOCKED("已锁定"),
    CONFIRMED("已确认"),
    CHECKED_IN("已入住"),
    CHECKED_OUT("已退房"),
    CANCELLED("已取消"),
    TIMEOUT_CANCELLED("超时取消");

    private String description;

    BookingStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
