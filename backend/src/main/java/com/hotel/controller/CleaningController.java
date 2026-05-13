package com.hotel.controller;

import com.hotel.model.Room;
import com.hotel.service.CleaningService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cleaning")
public class CleaningController {

    @Autowired
    private CleaningService cleaningService;

    @GetMapping("/rooms")
    public ResponseEntity<List<Room>> getCleaningRooms() {
        return ResponseEntity.ok(cleaningService.getCleaningRooms());
    }

    @PostMapping("/rooms/{id}/clean")
    public ResponseEntity<?> markCleaned(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(cleaningService.markCleaned(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
