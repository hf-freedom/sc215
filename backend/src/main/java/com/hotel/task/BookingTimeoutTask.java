package com.hotel.task;

import com.hotel.model.Booking;
import com.hotel.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class BookingTimeoutTask {

    @Autowired
    private BookingService bookingService;

    @Value("${booking.timeout-minutes:30}")
    private int timeoutMinutes;

    @Scheduled(fixedRate = 60000)
    public void cancelTimeoutBookings() {
        LocalDateTime timeoutTime = LocalDateTime.now().minusMinutes(timeoutMinutes);
        List<Booking> timeoutBookings = bookingService.getLockedBookingsBefore(timeoutTime);
        
        for (Booking booking : timeoutBookings) {
            bookingService.timeoutCancel(booking.getId());
        }
    }
}
