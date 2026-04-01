package com.hotel.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(name = "check_in_date", nullable = false)
    private LocalDate checkInDate;

    @Column(name = "check_out_date", nullable = false)
    private LocalDate checkOutDate;

    @Column(nullable = false)
    @Builder.Default
    private String status = "BOOKED";  // BOOKED / CANCELLED

    // Original price before discount
    @Column(name = "original_price", nullable = false)
    private Double originalPrice;

    // Final price after discount applied
    @Column(name = "final_price", nullable = false)
    private Double finalPrice;

    // Whether first-time discount was applied
    @Column(name = "discount_applied", nullable = false)
    @Builder.Default
    private boolean discountApplied = false;

    // Discount percentage that was applied (e.g. 10.0)
    @Column(name = "discount_percent")
    private Double discountPercent;
}
