package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.BookTableRequest;
import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.entity.RestaurantTable;
import com.restaurant.reservation.entity.User;
import com.restaurant.reservation.enums.ReservationStatus;
import com.restaurant.reservation.exception.BadRequestException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.repository.ReservationRepository;
import com.restaurant.reservation.repository.RestaurantTableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final UserService userService;

    public Reservation bookTable(BookTableRequest request) {
        User customer = userService.getById(request.getCustomerId());

        RestaurantTable table;
        if (request.getTableId() != null) {
            table = tableRepository.findById(request.getTableId())
                    .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
            ensureTableFree(table.getId(), request);
        } else {
            table = findAvailableTable(request);
        }

        Reservation reservation = Reservation.builder()
                .customer(customer)
                .table(table)
                .reservationDate(request.getReservationDate())
                .reservationTime(request.getReservationTime())
                .guestCount(request.getGuestCount())
                .status(ReservationStatus.PENDING)
                .build();

        return reservationRepository.save(reservation);
    }

    private void ensureTableFree(Long tableId, BookTableRequest request) {
        List<Reservation> clashing = reservationRepository.findByReservationDateAndTableIdAndStatusNot(
                request.getReservationDate(), tableId, ReservationStatus.CANCELLED);
        boolean taken = clashing.stream()
                .anyMatch(r -> r.getReservationTime().equals(request.getReservationTime()));
        if (taken) {
            throw new BadRequestException("Selected table is already booked for this date/time");
        }
    }

    private RestaurantTable findAvailableTable(BookTableRequest request) {
        List<RestaurantTable> allTables = tableRepository.findAll();
        for (RestaurantTable table : allTables) {
            if (table.getCapacity() < request.getGuestCount()) continue;
            List<Reservation> clashing = reservationRepository.findByReservationDateAndTableIdAndStatusNot(
                    request.getReservationDate(), table.getId(), ReservationStatus.CANCELLED);
            boolean taken = clashing.stream()
                    .anyMatch(r -> r.getReservationTime().equals(request.getReservationTime()));
            if (!taken) {
                return table;
            }
        }
        throw new BadRequestException("No tables available for the selected date/time/guest count");
    }

    public List<Reservation> getByCustomer(Long customerId) {
        return reservationRepository.findByCustomerId(customerId);
    }

    public List<Reservation> getAll() {
        return reservationRepository.findAll();
    }

    public Reservation getById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found: " + id));
    }

    public Reservation cancel(Long id, Long customerId) {
        Reservation reservation = getById(id);
        if (customerId != null && !reservation.getCustomer().getId().equals(customerId)) {
            throw new BadRequestException("You can only cancel your own reservation");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(reservation);
    }

    public Reservation updateStatus(Long id, ReservationStatus status) {
        Reservation reservation = getById(id);
        reservation.setStatus(status);
        return reservationRepository.save(reservation);
    }
}
