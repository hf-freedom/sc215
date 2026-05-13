package com.hotel.model;

public enum MemberLevel {
    NORMAL("普通会员", 1.0),
    SILVER("银卡会员", 0.95),
    GOLD("金卡会员", 0.9),
    PLATINUM("白金会员", 0.85);

    private String description;
    private double discount;

    MemberLevel(String description, double discount) {
        this.description = description;
        this.discount = discount;
    }

    public String getDescription() {
        return description;
    }

    public double getDiscount() {
        return discount;
    }
}
