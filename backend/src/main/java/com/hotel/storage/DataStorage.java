package com.hotel.storage;

import com.hotel.model.*;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class DataStorage {
    public final ConcurrentHashMap<Long, RoomType> roomTypes = new ConcurrentHashMap<>();
    public final ConcurrentHashMap<Long, Room> rooms = new ConcurrentHashMap<>();
    public final ConcurrentHashMap<Long, User> users = new ConcurrentHashMap<>();
    public final ConcurrentHashMap<Long, Booking> bookings = new ConcurrentHashMap<>();

    public final AtomicLong roomTypeIdGenerator = new AtomicLong(1);
    public final AtomicLong roomIdGenerator = new AtomicLong(1);
    public final AtomicLong userIdGenerator = new AtomicLong(1);
    public final AtomicLong bookingIdGenerator = new AtomicLong(1);
}
