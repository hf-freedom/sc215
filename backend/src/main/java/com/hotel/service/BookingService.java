package com.hotel.service;

import com.hotel.model.*;
import com.hotel.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingService {

    @Autowired
    private DataStorage dataStorage;

    @Autowired
    private RoomService roomService;

    @Autowired
    private PriceService priceService;

    @Value("${booking.max-bookings-per-user-per-day:3}")
    private int maxBookingsPerUserPerDay;

    public Booking lockRoom(Long roomId, Long userId, LocalDate checkInDate, LocalDate checkOutDate, int guestCount) {
        if (!roomService.isAvailable(roomId)) {
            throw new RuntimeException("房间不可用");
        }

        Room room = roomService.getById(roomId);
        if (room.getStatus() == RoomStatus.MAINTENANCE) {
            throw new RuntimeException("房间正在维修中，无法预订");
        }

        long userBookingCount = dataStorage.bookings.values().stream()
                .filter(b -> b.getUserId().equals(userId))
                .filter(b -> b.getCheckInDate().equals(checkInDate))
                .filter(b -> b.getStatus() != BookingStatus.CANCELLED && b.getStatus() != BookingStatus.TIMEOUT_CANCELLED)
                .count();

        if (userBookingCount >= maxBookingsPerUserPerDay) {
            throw new RuntimeException("同一用户同一天不能预订超过" + maxBookingsPerUserPerDay + "个房间");
        }

        User user = dataStorage.users.get(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        RoomType roomType = dataStorage.roomTypes.get(room.getRoomTypeId());
        BigDecimal totalPrice = priceService.calculatePrice(roomType, checkInDate, checkOutDate, user.getMemberLevel());

        Booking booking = new Booking();
        booking.setId(dataStorage.bookingIdGenerator.getAndIncrement());
        booking.setRoomId(roomId);
        booking.setUserId(userId);
        booking.setCheckInDate(checkInDate);
        booking.setCheckOutDate(checkOutDate);
        booking.setGuestCount(guestCount);
        booking.setTotalPrice(totalPrice);
        booking.setPaidAmount(BigDecimal.ZERO);
        booking.setStatus(BookingStatus.LOCKED);
        booking.setLockedAt(LocalDateTime.now());

        roomService.updateStatus(roomId, RoomStatus.BOOKED);
        dataStorage.bookings.put(booking.getId(), booking);

        return booking;
    }

    public Booking pay(Long bookingId, BigDecimal amount) {
        Booking booking = dataStorage.bookings.get(bookingId);
        if (booking == null) {
            throw new RuntimeException("订单不存在");
        }

        if (booking.getStatus() != BookingStatus.LOCKED) {
            throw new RuntimeException("订单状态不正确，无法支付");
        }

        booking.setPaidAmount(amount);
        booking.setPaidAt(LocalDateTime.now());
        booking.setStatus(BookingStatus.CONFIRMED);

        return booking;
    }

    public Booking checkIn(Long bookingId) {
        Booking booking = dataStorage.bookings.get(bookingId);
        if (booking == null) {
            throw new RuntimeException("订单不存在");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException("订单状态不正确，无法入住");
        }

        booking.setCheckInAt(LocalDateTime.now());
        booking.setStatus(BookingStatus.CHECKED_IN);
        roomService.updateStatus(booking.getRoomId(), RoomStatus.OCCUPIED);

        return booking;
    }

    public Booking checkOut(Long bookingId) {
        Booking booking = dataStorage.bookings.get(bookingId);
        if (booking == null) {
            throw new RuntimeException("订单不存在");
        }

        if (booking.getStatus() != BookingStatus.CHECKED_IN) {
            throw new RuntimeException("订单状态不正确，无法退房");
        }

        booking.setCheckOutAt(LocalDateTime.now());
        booking.setStatus(BookingStatus.CHECKED_OUT);
        roomService.updateStatus(booking.getRoomId(), RoomStatus.CLEANING);

        return booking;
    }

    public Booking cancel(Long bookingId, String reason) {
        Booking booking = dataStorage.bookings.get(bookingId);
        if (booking == null) {
            throw new RuntimeException("订单不存在");
        }

        if (booking.getStatus() == BookingStatus.CHECKED_IN || booking.getStatus() == BookingStatus.CHECKED_OUT) {
            throw new RuntimeException("订单已入住或已退房，无法取消");
        }

        BigDecimal cancellationFee = calculateCancellationFee(booking);
        booking.setCancellationFee(cancellationFee);
        booking.setCancelReason(reason);
        booking.setCancelledAt(LocalDateTime.now());
        booking.setStatus(BookingStatus.CANCELLED);

        roomService.updateStatus(booking.getRoomId(), RoomStatus.AVAILABLE);

        return booking;
    }

    private BigDecimal calculateCancellationFee(Booking booking) {
        LocalDate checkInDate = booking.getCheckInDate();
        LocalDate today = LocalDate.now();
        long daysUntilCheckIn = ChronoUnit.DAYS.between(today, checkInDate);

        if (daysUntilCheckIn >= 7) {
            return BigDecimal.ZERO;
        } else if (daysUntilCheckIn >= 3) {
            return booking.getTotalPrice().multiply(new BigDecimal("0.2"));
        } else if (daysUntilCheckIn >= 1) {
            return booking.getTotalPrice().multiply(new BigDecimal("0.5"));
        } else {
            return booking.getTotalPrice();
        }
    }

    public void timeoutCancel(Long bookingId) {
        Booking booking = dataStorage.bookings.get(bookingId);
        if (booking != null && booking.getStatus() == BookingStatus.LOCKED) {
            booking.setCancelledAt(LocalDateTime.now());
            booking.setStatus(BookingStatus.TIMEOUT_CANCELLED);
            booking.setCancelReason("支付超时");
            roomService.updateStatus(booking.getRoomId(), RoomStatus.AVAILABLE);
        }
    }

    public Booking getById(Long id) {
        return dataStorage.bookings.get(id);
    }

    public List<Booking> getAll() {
        return dataStorage.bookings.values().stream().collect(Collectors.toList());
    }

    public List<Booking> getByStatus(BookingStatus status) {
        return dataStorage.bookings.values().stream()
                .filter(b -> b.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Booking> getLockedBookingsBefore(LocalDateTime time) {
        return dataStorage.bookings.values().stream()
                .filter(b -> b.getStatus() == BookingStatus.LOCKED)
                .filter(b -> b.getLockedAt().isBefore(time))
                .collect(Collectors.toList());
    }
}
