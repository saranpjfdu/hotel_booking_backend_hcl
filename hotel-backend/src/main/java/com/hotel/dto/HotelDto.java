package com.hotel.dto;

import lombok.*;

public class HotelDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        private String name;
        private String location;
        private String description;
        private String imageUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private String name;
        private String location;
        private String description;
        private String imageUrl;
        private Long managerId;
        private String managerName;
    }
}
