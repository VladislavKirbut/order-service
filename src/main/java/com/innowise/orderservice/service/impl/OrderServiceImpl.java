package com.innowise.orderservice.service.impl;

import com.innowise.orderservice.client.UserClientService;
import com.innowise.orderservice.dto.request.CreateOrderItemRequest;
import com.innowise.orderservice.dto.request.CreateOrderRequest;
import com.innowise.orderservice.dto.request.UpdateOrderRequest;
import com.innowise.orderservice.dto.response.OrderResponse;
import com.innowise.orderservice.dto.response.UserResponse;
import com.innowise.orderservice.entity.Item;
import com.innowise.orderservice.entity.Order;
import com.innowise.orderservice.entity.OrderItem;
import com.innowise.orderservice.entity.OrderStatus;
import com.innowise.orderservice.exception.ItemNotFoundException;
import com.innowise.orderservice.exception.OrderNotFoundException;
import com.innowise.orderservice.mapper.OrderMapper;
import com.innowise.orderservice.repository.ItemRepository;
import com.innowise.orderservice.repository.OrderRepository;
import com.innowise.orderservice.repository.specification.OrderSpecification;
import com.innowise.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ItemRepository itemRepository;

    private final OrderMapper orderMapper;

    private final UserClientService userClientService;

    @Override
    @Transactional
    public OrderResponse create(CreateOrderRequest request, String email) {

        UserResponse user = userClientService.getByEmail(email);

        Order order = Order.builder()
                .userId(user.id())
                .status(OrderStatus.CREATED)
                .totalPrice(BigDecimal.ZERO)
                .deleted(false)
                .build();

        order.setTotalPrice(addItems(order, request.items()));

        Order savedOrder = orderRepository.save(order);

        return orderMapper.toResponse(savedOrder, user);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getById(Long id, String email) {

        UserResponse user = userClientService.getByEmail(email);

        Order order = orderRepository.findByIdAndUserIdAndDeletedFalse(id, user.id())
                .orElseThrow(() -> new OrderNotFoundException(id));

        return orderMapper.toResponse(order, user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getUserOrders(String email) {

        UserResponse user = userClientService.getByEmail(email);

        return orderRepository
                .findAllByUserIdAndDeletedFalse(user.id())
                .stream()
                .map(order -> orderMapper.toResponse(order, user))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getAll(
            Long userId,
            LocalDateTime createdFrom,
            LocalDateTime createdTo,
            Set<OrderStatus> statuses,
            Pageable pageable) {

        Specification<Order> specification =
                Specification.where(OrderSpecification.notDeleted());

        if (userId != null) {
            specification = specification.and(
                    OrderSpecification.userId(userId)
            );
        }

        if (createdFrom != null) {
            specification = specification.and(
                    OrderSpecification.createdAtFrom(createdFrom)
            );
        }

        if (createdTo != null) {
            specification = specification.and(
                    OrderSpecification.createdAtTo(createdTo)
            );
        }

        if (statuses != null && !statuses.isEmpty()) {
            specification = specification.and(
                    OrderSpecification.statusIn(statuses)
            );
        }

        Page<Order> orders = orderRepository.findAll(specification, pageable);

        List<Long> userIds = orders.getContent().stream()
                .map(Order::getUserId)
                .distinct()
                .toList();

        Map<Long, UserResponse> usersById = userClientService.getByIds(userIds)
                .stream()
                .collect(Collectors.toMap(
                        UserResponse::id,
                        user -> user
                ));

        return orders.map(order ->
                orderMapper.toResponse(
                        order,
                        usersById.get(order.getUserId())
                ));
    }

    @Override
    @Transactional
    public OrderResponse update(Long id, String email, UpdateOrderRequest request) {

        UserResponse user = userClientService.getByEmail(email);

        Order order = orderRepository.findByIdAndUserIdAndDeletedFalse(id, user.id())
                .orElseThrow(() -> new OrderNotFoundException(id));

        order.getItems().clear();

        order.setTotalPrice(addItems(order, request.items()));

        Order updatedOrder = orderRepository.save(order);

        return orderMapper.toResponse(updatedOrder, user);
    }

    @Transactional
    @Override
    public void delete(Long id, Long userId) {

        Order order = orderRepository.findByIdAndUserIdAndDeletedFalse(id, userId)
                .orElseThrow(() -> new OrderNotFoundException(id));

        order.setDeleted(true);
    }

    private BigDecimal addItems(
            Order order,
            List<CreateOrderItemRequest> itemRequests
    ) {

        BigDecimal totalPrice = BigDecimal.ZERO;

        for (CreateOrderItemRequest itemRequest : itemRequests) {

            Item item = itemRepository.findById(itemRequest.itemId())
                    .orElseThrow(() -> new ItemNotFoundException(itemRequest.itemId()));

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .item(item)
                    .quantity(itemRequest.quantity())
                    .build();

            order.getItems().add(orderItem);

            totalPrice = totalPrice.add(
                    item.getPrice().multiply(BigDecimal.valueOf(itemRequest.quantity()))
            );
        }

        return totalPrice;
    }

}
