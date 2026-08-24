package com.innowise.orderservice.service;

import com.innowise.orderservice.dto.request.CreateOrderRequest;
import com.innowise.orderservice.dto.request.UpdateOrderRequest;
import com.innowise.orderservice.dto.response.OrderResponse;
import com.innowise.orderservice.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public interface OrderService {

    OrderResponse create(CreateOrderRequest request, String email);

    OrderResponse getCurrentUserOrderById(Long id, String email);

    OrderResponse getById(Long id);

    Page<OrderResponse> getFiltered(
        Long userId,
        LocalDateTime createdFrom,
        LocalDateTime createdTo,
        Set<OrderStatus> statuses,
        Boolean deleted,
        Pageable pageable
    );

    OrderResponse update(Long id, String email, UpdateOrderRequest request);

    void delete(Long id, Long userId);

}
