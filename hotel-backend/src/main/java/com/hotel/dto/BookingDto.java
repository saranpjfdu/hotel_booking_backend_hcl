package com.hotel.dto;

import lombok.*;
import java.time.LocalDate;

public class BookingDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        private Long roomId;
        private LocalDate checkInDate;
        private LocalDate checkOutDate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private Long userId;
        private String userName;
        private Long roomId;
        private String roomType;
        private Long hotelId;
        private String hotelName;
        private String hotelLocation;
        private LocalDate checkInDate;
        private LocalDate checkOutDate;
        private String status;
        private Double originalPrice;
        private Double finalPrice;
        private boolean discountApplied;
        private Double discountPercent;
        private long nights;
    }
}
