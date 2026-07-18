package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.OrderFoodRequest;
import com.restaurant.reservation.entity.*;
import com.restaurant.reservation.enums.OrderStatus;
import com.restaurant.reservation.exception.BadRequestException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.repository.OrderRepository;
import com.restaurant.reservation.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ReservationRepository reservationRepository;
    private final UserService userService;
    private final MenuService menuService;

    public Order placeOrder(OrderFoodRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BadRequestException("Order must contain at least one item");
        }

        User customer = userService.getById(request.getCustomerId());

        Reservation reservation = null;
        if (request.getReservationId() != null) {
            reservation = reservationRepository.findById(request.getReservationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        }

        Order order = Order.builder()
                .customer(customer)
                .reservation(reservation)
                .status(OrderStatus.PLACED)
                .totalAmount(BigDecimal.ZERO)
                .items(new ArrayList<>())
                .build();

        BigDecimal total = BigDecimal.ZERO;
        for (OrderFoodRequest.OrderItemRequest itemReq : request.getItems()) {
            MenuItem menuItem = menuService.getById(itemReq.getMenuItemId());
            if (!Boolean.TRUE.equals(menuItem.getIsAvailable())) {
                throw new BadRequestException(menuItem.getName() + " is currently unavailable");
            }
            BigDecimal lineTotal = menuItem.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            total = total.add(lineTotal);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .menuItem(menuItem)
                    .quantity(itemReq.getQuantity())
                    .price(menuItem.getPrice())
                    .build();
            order.getItems().add(orderItem);
        }
        order.setTotalAmount(total);

        return orderRepository.save(order);
    }

    public List<Order> getByCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    public List<Order> getAll() {
        return orderRepository.findAll();
    }

    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
    }

    public Order updateStatus(Long id, OrderStatus status) {
        Order order = getById(id);
        order.setStatus(status);
        return orderRepository.save(order);
    }

    public Order cancel(Long id, Long customerId) {
        Order order = getById(id);
        if (customerId != null && !order.getCustomer().getId().equals(customerId)) {
            throw new BadRequestException("You can only cancel your own order");
        }
        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }
}
