package com.hotel.model;

import java.math.BigDecimal;
import java.util.List;

public class PriceRule {
    private MemberDiscount memberDiscount;
    private DateSurcharge dateSurcharge;
    private List<Holiday> holidays;

    public static class MemberDiscount {
        private BigDecimal normal;
        private BigDecimal silver;
        private BigDecimal gold;
        private BigDecimal platinum;

        public BigDecimal getNormal() { return normal; }
        public void setNormal(BigDecimal normal) { this.normal = normal; }
        public BigDecimal getSilver() { return silver; }
        public void setSilver(BigDecimal silver) { this.silver = silver; }
        public BigDecimal getGold() { return gold; }
        public void setGold(BigDecimal gold) { this.gold = gold; }
        public BigDecimal getPlatinum() { return platinum; }
        public void setPlatinum(BigDecimal platinum) { this.platinum = platinum; }
    }

    public static class DateSurcharge {
        private BigDecimal weekend;
        private BigDecimal holiday;

        public BigDecimal getWeekend() { return weekend; }
        public void setWeekend(BigDecimal weekend) { this.weekend = weekend; }
        public BigDecimal getHoliday() { return holiday; }
        public void setHoliday(BigDecimal holiday) { this.holiday = holiday; }
    }

    public static class Holiday {
        private String name;
        private String date;
        private String description;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public MemberDiscount getMemberDiscount() { return memberDiscount; }
    public void setMemberDiscount(MemberDiscount memberDiscount) { this.memberDiscount = memberDiscount; }
    public DateSurcharge getDateSurcharge() { return dateSurcharge; }
    public void setDateSurcharge(DateSurcharge dateSurcharge) { this.dateSurcharge = dateSurcharge; }
    public List<Holiday> getHolidays() { return holidays; }
    public void setHolidays(List<Holiday> holidays) { this.holidays = holidays; }
}
