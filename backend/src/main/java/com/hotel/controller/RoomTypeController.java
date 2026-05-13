package com.hotel.controller;

import com.hotel.model.RoomType;
import com.hotel.service.RoomTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/room-types")
public class RoomTypeController {

    @Autowired
    private RoomTypeService roomTypeService;

    @PostMapping
    public ResponseEntity<RoomType> create(@RequestBody RoomType roomType) {
        return ResponseEntity.ok(roomTypeService.create(roomType));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoomType> getById(@PathVariable Long id) {
        RoomType roomType = roomTypeService.getById(id);
        return roomType != null ? ResponseEntity.ok(roomType) : ResponseEntity.notFound().build();
    }

    @GetMapping
    public ResponseEntity<List<RoomType>> getAll() {
        return ResponseEntity.ok(roomTypeService.getAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoomType> update(@PathVariable Long id, @RequestBody RoomType roomType) {
        RoomType updated = roomTypeService.update(id, roomType);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return roomTypeService.delete(id) ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
}
