package com.restaurant.reservation.service;

import com.restaurant.reservation.entity.RestaurantTable;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.repository.RestaurantTableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TableService {

    private final RestaurantTableRepository tableRepository;

    public List<RestaurantTable> getAll() {
        return tableRepository.findAll();
    }

    public RestaurantTable create(RestaurantTable table) {
        return tableRepository.save(table);
    }

    public RestaurantTable getById(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found: " + id));
    }

    public void delete(Long id) {
        tableRepository.deleteById(id);
    }
}
