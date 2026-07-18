package com.restaurant.reservation.repository;

import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByReservationDateAndTableId(LocalDate date, Long tableId);

    List<Reservation> findByReservationDateAndTableIdAndStatusNot(
            LocalDate date, Long tableId, ReservationStatus status);
}
