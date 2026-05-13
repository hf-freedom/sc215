package com.hotel.model;

public enum RoomStatus {
    AVAILABLE("空闲"),
    BOOKED("已预订"),
    OCCUPIED("已入住"),
    CLEANING("待清洁"),
    MAINTENANCE("维修中");

    private String description;

    RoomStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
