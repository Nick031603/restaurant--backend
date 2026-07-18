package com.restaurant.reservation.service;

import com.restaurant.reservation.entity.MenuItem;
import com.restaurant.reservation.entity.Order;
import com.restaurant.reservation.entity.OrderItem;
import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.enums.OrderStatus;
import com.restaurant.reservation.enums.ReservationStatus;
import com.restaurant.reservation.repository.OrderRepository;
import com.restaurant.reservation.repository.ReservationRepository;
import com.restaurant.reservation.repository.UserRepository;
import com.restaurant.reservation.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final OrderRepository orderRepository;
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;

    public Map<String, Object> getSummary() {
        List<Order> allOrders = orderRepository.findAll();
        List<Reservation> allReservations = reservationRepository.findAll();

        BigDecimal totalRevenue = allOrders.stream()
                .filter(o -> o.getStatus() != OrderStatus.CANCELLED)
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalReservations = allReservations.size();
        long confirmedReservations = allReservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.CONFIRMED).count();
        long cancelledReservations = allReservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.CANCELLED).count();

        long totalOrders = allOrders.size();
        long totalCustomers = userRepository.findByRole(Role.CUSTOMER).size();

        // Most popular menu items by quantity sold
        Map<String, Integer> itemCounts = new HashMap<>();
        for (Order order : allOrders) {
            if (order.getStatus() == OrderStatus.CANCELLED) continue;
            for (OrderItem oi : order.getItems()) {
                MenuItem mi = oi.getMenuItem();
                itemCounts.merge(mi.getName(), oi.getQuantity(), Integer::sum);
            }
        }
        List<Map.Entry<String, Integer>> topItems = itemCounts.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(5)
                .collect(Collectors.toList());

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("totalRevenue", totalRevenue);
        report.put("totalOrders", totalOrders);
        report.put("totalReservations", totalReservations);
        report.put("confirmedReservations", confirmedReservations);
        report.put("cancelledReservations", cancelledReservations);
        report.put("totalCustomers", totalCustomers);
        report.put("topSellingItems", topItems);
        return report;
    }
}
