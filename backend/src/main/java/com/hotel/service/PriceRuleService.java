package com.hotel.service;

import com.hotel.model.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PriceRuleService {

    private PriceRule currentRule;

    public PriceRuleService() {
        initDefaultRules();
    }

    private void initDefaultRules() {
        PriceRule.MemberDiscount memberDiscount = new PriceRule.MemberDiscount();
        memberDiscount.setNormal(new BigDecimal("1.00"));
        memberDiscount.setSilver(new BigDecimal("0.95"));
        memberDiscount.setGold(new BigDecimal("0.90"));
        memberDiscount.setPlatinum(new BigDecimal("0.85"));

        PriceRule.DateSurcharge dateSurcharge = new PriceRule.DateSurcharge();
        dateSurcharge.setWeekend(new BigDecimal("0.20"));
        dateSurcharge.setHoliday(new BigDecimal("0.50"));

        List<PriceRule.Holiday> holidays = new ArrayList<>();
        holidays.add(createHoliday("元旦", "2026-01-01", "新年第一天"));
        holidays.add(createHoliday("春节", "2026-02-17", "农历新年"));
        holidays.add(createHoliday("劳动节", "2026-05-01", "五一劳动节"));
        holidays.add(createHoliday("国庆节", "2026-10-01", "国庆假期"));
        holidays.add(createHoliday("圣诞节", "2026-12-25", "圣诞节"));

        currentRule = new PriceRule();
        currentRule.setMemberDiscount(memberDiscount);
        currentRule.setDateSurcharge(dateSurcharge);
        currentRule.setHolidays(holidays);
    }

    private PriceRule.Holiday createHoliday(String name, String date, String description) {
        PriceRule.Holiday holiday = new PriceRule.Holiday();
        holiday.setName(name);
        holiday.setDate(date);
        holiday.setDescription(description);
        return holiday;
    }

    public PriceRule getCurrentRule() {
        return currentRule;
    }

    public PriceRule updateRule(PriceRule rule) {
        this.currentRule = rule;
        return currentRule;
    }

    public PriceRule resetToDefault() {
        initDefaultRules();
        return currentRule;
    }

    public BigDecimal calculatePrice(RoomType roomType, LocalDate checkInDate, LocalDate checkOutDate, MemberLevel memberLevel) {
        if (roomType == null || roomType.getBasePrice() == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal basePrice = roomType.getBasePrice();
        long days = java.time.temporal.ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        if (days <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalBasePrice = basePrice.multiply(new BigDecimal(days));
        BigDecimal memberDiscount = getMemberDiscount(memberLevel);
        BigDecimal afterDiscount = totalBasePrice.multiply(memberDiscount);

        Set<String> holidayDates = ConcurrentHashMap.newKeySet();
        for (PriceRule.Holiday holiday : currentRule.getHolidays()) {
            holidayDates.add(holiday.getDate());
        }

        BigDecimal weekendSurcharge = BigDecimal.ZERO;
        BigDecimal holidaySurcharge = BigDecimal.ZERO;
        BigDecimal weekendRate = currentRule.getDateSurcharge().getWeekend();
        BigDecimal holidayRate = currentRule.getDateSurcharge().getHoliday();

        for (int i = 0; i < days; i++) {
            LocalDate currentDate = checkInDate.plusDays(i);
            DayOfWeek dayOfWeek = currentDate.getDayOfWeek();
            
            if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
                weekendSurcharge = weekendSurcharge.add(basePrice.multiply(weekendRate));
            }
            
            if (holidayDates.contains(currentDate.toString())) {
                holidaySurcharge = holidaySurcharge.add(basePrice.multiply(holidayRate));
            }
        }

        return afterDiscount.add(weekendSurcharge).add(holidaySurcharge).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal getMemberDiscount(MemberLevel level) {
        if (level == null) {
            return BigDecimal.ONE;
        }
        PriceRule.MemberDiscount discount = currentRule.getMemberDiscount();
        switch (level) {
            case SILVER:
                return discount.getSilver();
            case GOLD:
                return discount.getGold();
            case PLATINUM:
                return discount.getPlatinum();
            default:
                return discount.getNormal();
        }
    }
}
