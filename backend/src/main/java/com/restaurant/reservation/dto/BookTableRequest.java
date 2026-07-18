package com.restaurant.reservation.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class BookTableRequest {
    @NotNull
    private Long customerId;

    @NotNull
    private Integer guestCount;

    @NotNull
    private LocalDate reservationDate;

    @NotNull
    private LocalTime reservationTime;

    // Optional - if not provided, system auto-assigns an available table
    private Long tableId;
}
