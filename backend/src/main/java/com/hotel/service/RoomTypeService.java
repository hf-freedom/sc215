package com.hotel.service;

import com.hotel.model.RoomType;
import com.hotel.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoomTypeService {

    @Autowired
    private DataStorage dataStorage;

    public RoomType create(RoomType roomType) {
        roomType.setId(dataStorage.roomTypeIdGenerator.getAndIncrement());
        dataStorage.roomTypes.put(roomType.getId(), roomType);
        return roomType;
    }

    public RoomType getById(Long id) {
        return dataStorage.roomTypes.get(id);
    }

    public List<RoomType> getAll() {
        return dataStorage.roomTypes.values().stream().collect(Collectors.toList());
    }

    public RoomType update(Long id, RoomType roomType) {
        RoomType existing = dataStorage.roomTypes.get(id);
        if (existing != null) {
            roomType.setId(id);
            dataStorage.roomTypes.put(id, roomType);
            return roomType;
        }
        return null;
    }

    public boolean delete(Long id) {
        return dataStorage.roomTypes.remove(id) != null;
    }
}
