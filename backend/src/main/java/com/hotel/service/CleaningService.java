package com.hotel.service;

import com.hotel.model.Room;
import com.hotel.model.RoomStatus;
import com.hotel.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CleaningService {

    @Autowired
    private DataStorage dataStorage;

    @Autowired
    private RoomService roomService;

    public List<Room> getCleaningRooms() {
        return dataStorage.rooms.values().stream()
                .filter(room -> room.getStatus() == RoomStatus.CLEANING)
                .collect(Collectors.toList());
    }

    public Room markCleaned(Long roomId) {
        Room room = dataStorage.rooms.get(roomId);
        if (room != null && room.getStatus() == RoomStatus.CLEANING) {
            room.setStatus(RoomStatus.AVAILABLE);
            return room;
        }
        throw new RuntimeException("房间不在待清洁状态");
    }
}
