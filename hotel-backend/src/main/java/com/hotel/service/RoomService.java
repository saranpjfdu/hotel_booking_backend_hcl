package com.hotel.service;

import com.hotel.dto.RoomDto;
import com.hotel.entity.Hotel;
import com.hotel.entity.Room;
import com.hotel.repository.HotelRepository;
import com.hotel.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;

    public List<RoomDto.Response> getRoomsByHotel(Long hotelId) {
        return roomRepository.findByHotelId(hotelId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public RoomDto.Response createRoom(RoomDto.Request request) {
        Hotel hotel = hotelRepository.findById(request.getHotelId())
                .orElseThrow(() -> new RuntimeException("Hotel not found"));
        Room room = Room.builder()
                .hotel(hotel)
                .type(request.getType())
                .price(request.getPrice())
                .capacity(request.getCapacity())
                .availableRooms(request.getAvailableRooms())
                .build();
        return toResponse(roomRepository.save(room));
    }

    public RoomDto.Response updateRoom(Long id, RoomDto.Request request) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room not found"));
        room.setType(request.getType());
        room.setPrice(request.getPrice());
        room.setCapacity(request.getCapacity());
        room.setAvailableRooms(request.getAvailableRooms());
        return toResponse(roomRepository.save(room));
    }

    public void deleteRoom(Long id) {
        roomRepository.deleteById(id);
    }

    private RoomDto.Response toResponse(Room room) {
        return RoomDto.Response.builder()
                .id(room.getId())
                .hotelId(room.getHotel().getId())
                .hotelName(room.getHotel().getName())
                .type(room.getType())
                .price(room.getPrice())
                .capacity(room.getCapacity())
                .availableRooms(room.getAvailableRooms())
                .build();
    }
}
