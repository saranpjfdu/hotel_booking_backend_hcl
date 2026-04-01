package com.hotel.service;

import com.hotel.dto.BookingDto;
import com.hotel.entity.Booking;
import com.hotel.entity.Room;
import com.hotel.entity.User;
import com.hotel.repository.BookingRepository;
import com.hotel.repository.RoomRepository;
import com.hotel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    @Value("${app.discount.first-booking}")
    private double firstBookingDiscountPercent;

    @Transactional
    public BookingDto.Response createBooking(BookingDto.Request request) {
        User user = getCurrentUser();
        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new RuntimeException("Room not found"));

        if (room.getAvailableRooms() <= 0) {
            throw new RuntimeException("No rooms available");
        }

        if (request.getCheckInDate().isAfter(request.getCheckOutDate()) ||
            request.getCheckInDate().isEqual(request.getCheckOutDate())) {
            throw new RuntimeException("Check-out must be after check-in");
        }

        long nights = ChronoUnit.DAYS.between(request.getCheckInDate(), request.getCheckOutDate());
        double originalPrice = room.getPrice() * nights;

        // First-Time Booking Discount Logic
        boolean isFirstBooking = !user.isHasBooked();
        double discountPercent = 0;
        double finalPrice = originalPrice;

        if (isFirstBooking) {
            discountPercent = firstBookingDiscountPercent;
            finalPrice = originalPrice - (originalPrice * discountPercent / 100);
        }

        Booking booking = Booking.builder()
                .user(user)
                .room(room)
                .checkInDate(request.getCheckInDate())
                .checkOutDate(request.getCheckOutDate())
                .status("BOOKED")
                .originalPrice(originalPrice)
                .finalPrice(finalPrice)
                .discountApplied(isFirstBooking)
                .discountPercent(isFirstBooking ? discountPercent : null)
                .build();

        bookingRepository.save(booking);

        // Decrement available rooms
        room.setAvailableRooms(room.getAvailableRooms() - 1);
        roomRepository.save(room);

        // Mark user as having booked
        if (isFirstBooking) {
            user.setHasBooked(true);
            userRepository.save(user);
        }

        return toResponse(booking, nights);
    }

    public List<BookingDto.Response> getMyBookings() {
        User user = getCurrentUser();
        return bookingRepository.findByUserId(user.getId())
                .stream()
                .map(b -> toResponse(b, ChronoUnit.DAYS.between(b.getCheckInDate(), b.getCheckOutDate())))
                .collect(Collectors.toList());
    }

    @Transactional
    public BookingDto.Response cancelBooking(Long id) {
        User user = getCurrentUser();
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Not authorized to cancel this booking");
        }

        if ("CANCELLED".equals(booking.getStatus())) {
            throw new RuntimeException("Booking already cancelled");
        }

        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);

        // Restore available rooms
        Room room = booking.getRoom();
        room.setAvailableRooms(room.getAvailableRooms() + 1);
        roomRepository.save(room);

        long nights = ChronoUnit.DAYS.between(booking.getCheckInDate(), booking.getCheckOutDate());
        return toResponse(booking, nights);
    }

    public List<BookingDto.Response> getBookingsByHotel(Long hotelId) {
        return bookingRepository.findByRoomHotelId(hotelId)
                .stream()
                .map(b -> toResponse(b, ChronoUnit.DAYS.between(b.getCheckInDate(), b.getCheckOutDate())))
                .collect(Collectors.toList());
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private BookingDto.Response toResponse(Booking booking, long nights) {
        Room room = booking.getRoom();
        return BookingDto.Response.builder()
                .id(booking.getId())
                .userId(booking.getUser().getId())
                .userName(booking.getUser().getName())
                .roomId(room.getId())
                .roomType(room.getType())
                .hotelId(room.getHotel().getId())
                .hotelName(room.getHotel().getName())
                .hotelLocation(room.getHotel().getLocation())
                .checkInDate(booking.getCheckInDate())
                .checkOutDate(booking.getCheckOutDate())
                .status(booking.getStatus())
                .originalPrice(booking.getOriginalPrice())
                .finalPrice(booking.getFinalPrice())
                .discountApplied(booking.isDiscountApplied())
                .discountPercent(booking.getDiscountPercent())
                .nights(nights)
                .build();
    }
}
