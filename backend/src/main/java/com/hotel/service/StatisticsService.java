package com.hotel.service;

import com.hotel.model.*;
import com.hotel.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
public class StatisticsService {

    @Autowired
    private DataStorage dataStorage;

    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        int totalRooms = dataStorage.rooms.size();
        int occupiedRooms = (int) dataStorage.rooms.values().stream()
                .filter(r -> r.getStatus() == RoomStatus.OCCUPIED).count();
        double occupancyRate = totalRooms > 0 ? (double) occupiedRooms / totalRooms * 100 : 0;
        stats.put("occupancyRate", String.format("%.2f%%", occupancyRate));

        int totalBookings = dataStorage.bookings.size();
        int cancelledBookings = (int) dataStorage.bookings.values().stream()
                .filter(b -> b.getStatus() == BookingStatus.CANCELLED || b.getStatus() == BookingStatus.TIMEOUT_CANCELLED).count();
        double cancellationRate = totalBookings > 0 ? (double) cancelledBookings / totalBookings * 100 : 0;
        stats.put("cancellationRate", String.format("%.2f%%", cancellationRate));

        Map<Long, BigDecimal> roomTypeRevenue = new HashMap<>();
        for (Booking booking : dataStorage.bookings.values()) {
            if (booking.getStatus() == BookingStatus.CHECKED_OUT || booking.getStatus() == BookingStatus.CONFIRMED || booking.getStatus() == BookingStatus.CHECKED_IN) {
                Room room = dataStorage.rooms.get(booking.getRoomId());
                if (room != null) {
                    BigDecimal current = roomTypeRevenue.getOrDefault(room.getRoomTypeId(), BigDecimal.ZERO);
                    roomTypeRevenue.put(room.getRoomTypeId(), current.add(booking.getPaidAmount()));
                }
            }
        }
        stats.put("roomTypeRevenue", roomTypeRevenue);

        int cleaningCount = (int) dataStorage.rooms.values().stream()
                .filter(r -> r.getStatus() == RoomStatus.CLEANING).count();
        stats.put("cleaningCount", cleaningCount);

        stats.put("totalRooms", totalRooms);
        stats.put("occupiedRooms", occupiedRooms);
        stats.put("availableRooms", totalRooms - occupiedRooms - cleaningCount);
        stats.put("totalBookings", totalBookings);
        stats.put("cancelledBookings", cancelledBookings);

        return stats;
    }
}
