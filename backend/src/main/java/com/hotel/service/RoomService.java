package com.hotel.service;

import com.hotel.model.Room;
import com.hotel.model.RoomStatus;
import com.hotel.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoomService {

    @Autowired
    private DataStorage dataStorage;

    public Room create(Room room) {
        room.setId(dataStorage.roomIdGenerator.getAndIncrement());
        room.setStatus(RoomStatus.AVAILABLE);
        dataStorage.rooms.put(room.getId(), room);
        return room;
    }

    public Room getById(Long id) {
        return dataStorage.rooms.get(id);
    }

    public List<Room> getAll() {
        return dataStorage.rooms.values().stream().collect(Collectors.toList());
    }

    public List<Room> getByStatus(RoomStatus status) {
        return dataStorage.rooms.values().stream()
                .filter(room -> room.getStatus() == status)
                .collect(Collectors.toList());
    }

    public Room updateStatus(Long id, RoomStatus status) {
        Room room = dataStorage.rooms.get(id);
        if (room != null) {
            room.setStatus(status);
            return room;
        }
        return null;
    }

    public Room update(Long id, Room room) {
        Room existing = dataStorage.rooms.get(id);
        if (existing != null) {
            room.setId(id);
            room.setStatus(existing.getStatus());
            dataStorage.rooms.put(id, room);
            return room;
        }
        return null;
    }

    public boolean delete(Long id) {
        return dataStorage.rooms.remove(id) != null;
    }

    public boolean isAvailable(Long roomId) {
        Room room = dataStorage.rooms.get(roomId);
        return room != null && room.getStatus() == RoomStatus.AVAILABLE;
    }
}
