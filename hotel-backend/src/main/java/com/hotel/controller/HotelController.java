package com.hotel.controller;

import com.hotel.dto.HotelDto;
import com.hotel.service.HotelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hotels")
@RequiredArgsConstructor
public class HotelController {
    private final HotelService hotelService;
    @GetMapping
    public ResponseEntity<List<HotelDto.Response>> getAllHotels(
            @RequestParam(required = false) String location) {
        return ResponseEntity.ok(hotelService.getAllHotels(location));
    }

    @GetMapping("/{id}")
    public ResponseEntity<HotelDto.Response> getHotelById(@PathVariable Long id) {
        return ResponseEntity.ok(hotelService.getHotelById(id));
    }

    @PostMapping
    public ResponseEntity<HotelDto.Response> createHotel(@RequestBody HotelDto.Request request) {
        return ResponseEntity.ok(hotelService.createHotel(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<HotelDto.Response> updateHotel(
            @PathVariable Long id, @RequestBody HotelDto.Request request) {
        return ResponseEntity.ok(hotelService.updateHotel(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHotel(@PathVariable Long id) {
        hotelService.deleteHotel(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/my")
    public ResponseEntity<List<HotelDto.Response>> getMyHotels() {
        return ResponseEntity.ok(hotelService.getMyHotels());
    }
}
