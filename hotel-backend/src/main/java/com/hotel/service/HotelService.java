package com.hotel.service;

import com.hotel.dto.HotelDto;
import com.hotel.entity.Hotel;
import com.hotel.entity.User;
import com.hotel.repository.HotelRepository;
import com.hotel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotelService {

    private final HotelRepository hotelRepository;
    private final UserRepository userRepository;

    public List<HotelDto.Response> getAllHotels(String location) {
        List<Hotel> hotels = (location != null && !location.isBlank())
                ? hotelRepository.findByLocationContainingIgnoreCase(location)
                : hotelRepository.findAll();
        return hotels.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public HotelDto.Response getHotelById(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hotel not found"));
        return toResponse(hotel);
    }

    public HotelDto.Response createHotel(HotelDto.Request request) {
        User manager = getCurrentUser();
        Hotel hotel = Hotel.builder()
                .name(request.getName())
                .location(request.getLocation())
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .manager(manager)
                .build();
        return toResponse(hotelRepository.save(hotel));
    }

    public HotelDto.Response updateHotel(Long id, HotelDto.Request request) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hotel not found"));
        hotel.setName(request.getName());
        hotel.setLocation(request.getLocation());
        hotel.setDescription(request.getDescription());
        hotel.setImageUrl(request.getImageUrl());
        return toResponse(hotelRepository.save(hotel));
    }

    public void deleteHotel(Long id) {
        hotelRepository.deleteById(id);
    }

    public List<HotelDto.Response> getMyHotels() {
        User manager = getCurrentUser();
        return hotelRepository.findByManagerId(manager.getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private HotelDto.Response toResponse(Hotel hotel) {
        return HotelDto.Response.builder()
                .id(hotel.getId())
                .name(hotel.getName())
                .location(hotel.getLocation())
                .description(hotel.getDescription())
                .imageUrl(hotel.getImageUrl())
                .managerId(hotel.getManager().getId())
                .managerName(hotel.getManager().getName())
                .build();
    }
}
