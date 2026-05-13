package com.hotel.service;

import com.hotel.model.MemberLevel;
import com.hotel.model.RoomType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class PriceService {

    public BigDecimal calculatePrice(RoomType roomType, LocalDate checkInDate, LocalDate checkOutDate, MemberLevel memberLevel) {
        if (roomType == null) {
            return BigDecimal.ZERO;
        }

        long days = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        BigDecimal totalPrice = BigDecimal.ZERO;
        LocalDate currentDate = checkInDate;

        for (int i = 0; i < days; i++) {
            BigDecimal dayPrice = roomType.getBasePrice();
            DayOfWeek dayOfWeek = currentDate.getDayOfWeek();

            if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
                dayPrice = dayPrice.multiply(new BigDecimal("1.2"));
            }

            if (isHoliday(currentDate)) {
                dayPrice = dayPrice.multiply(new BigDecimal("1.5"));
            }

            totalPrice = totalPrice.add(dayPrice);
            currentDate = currentDate.plusDays(1);
        }

        if (memberLevel != null) {
            totalPrice = totalPrice.multiply(new BigDecimal(memberLevel.getDiscount()));
        }

        return totalPrice;
    }

    private boolean isHoliday(LocalDate date) {
        int month = date.getMonthValue();
        int day = date.getDayOfMonth();

        if (month == 1 && day == 1) return true;
        if (month == 12 && day == 25) return true;
        if (month == 10 && day == 1) return true;
        if (month == 5 && day == 1) return true;

        return false;
    }
}
