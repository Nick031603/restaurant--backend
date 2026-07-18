package com.restaurant.reservation.controller;

import com.restaurant.reservation.dto.BookTableRequest;
import com.restaurant.reservation.dto.OrderFoodRequest;
import com.restaurant.reservation.entity.MenuItem;
import com.restaurant.reservation.entity.Order;
import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.service.MenuService;
import com.restaurant.reservation.service.OrderService;
import com.restaurant.reservation.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final ReservationService reservationService;
    private final OrderService orderService;
    private final MenuService menuService;

    // ---- Book Table ----
    @PostMapping("/reservations")
    public ResponseEntity<Reservation> bookTable(@RequestBody BookTableRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationService.bookTable(request));
    }

    @GetMapping("/reservations/{customerId}")
    public ResponseEntity<List<Reservation>> myReservations(@PathVariable Long customerId) {
        return ResponseEntity.ok(reservationService.getByCustomer(customerId));
    }

    // ---- Cancel Booking ----
    @PutMapping("/reservations/{id}/cancel")
    public ResponseEntity<Reservation> cancelReservation(@PathVariable Long id,
                                                           @RequestParam Long customerId) {
        return ResponseEntity.ok(reservationService.cancel(id, customerId));
    }

    // ---- Menu (read-only for customers) ----
    @GetMapping("/menu")
    public ResponseEntity<List<MenuItem>> viewMenu() {
        return ResponseEntity.ok(menuService.getAllAvailable());
    }

    // ---- Order Food ----
    @PostMapping("/orders")
    public ResponseEntity<Order> orderFood(@RequestBody OrderFoodRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.placeOrder(request));
    }

    @GetMapping("/orders/{customerId}")
    public ResponseEntity<List<Order>> myOrders(@PathVariable Long customerId) {
        return ResponseEntity.ok(orderService.getByCustomer(customerId));
    }

    @PutMapping("/orders/{id}/cancel")
    public ResponseEntity<Order> cancelOrder(@PathVariable Long id, @RequestParam Long customerId) {
        return ResponseEntity.ok(orderService.cancel(id, customerId));
    }
}
