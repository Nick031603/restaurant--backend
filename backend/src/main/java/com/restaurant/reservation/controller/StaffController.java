package com.restaurant.reservation.controller;

import com.restaurant.reservation.dto.UpdateStatusRequest;
import com.restaurant.reservation.entity.Order;
import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.enums.OrderStatus;
import com.restaurant.reservation.enums.ReservationStatus;
import com.restaurant.reservation.service.OrderService;
import com.restaurant.reservation.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
public class StaffController {

    private final ReservationService reservationService;
    private final OrderService orderService;

    // ---- Manage Reservations ----
    @GetMapping("/reservations")
    public ResponseEntity<List<Reservation>> allReservations() {
        return ResponseEntity.ok(reservationService.getAll());
    }

    @PutMapping("/reservations/{id}/status")
    public ResponseEntity<Reservation> updateReservationStatus(@PathVariable Long id,
                                                                 @RequestBody UpdateStatusRequest request) {
        ReservationStatus status = ReservationStatus.valueOf(request.getStatus().toUpperCase());
        return ResponseEntity.ok(reservationService.updateStatus(id, status));
    }

    // ---- Update Order Status ----
    @GetMapping("/orders")
    public ResponseEntity<List<Order>> allOrders() {
        return ResponseEntity.ok(orderService.getAll());
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(@PathVariable Long id,
                                                     @RequestBody UpdateStatusRequest request) {
        OrderStatus status = OrderStatus.valueOf(request.getStatus().toUpperCase());
        return ResponseEntity.ok(orderService.updateStatus(id, status));
    }
}
