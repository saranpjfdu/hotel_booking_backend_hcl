package com.hotel.dto;

import lombok.*;

public class RoomDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        private Long hotelId;
        private String type;
        private Double price;
        private Integer capacity;
        private Integer availableRooms;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private Long hotelId;
        private String hotelName;
        private String type;
        private Double price;
        private Integer capacity;
        private Integer availableRooms;
    }
}
