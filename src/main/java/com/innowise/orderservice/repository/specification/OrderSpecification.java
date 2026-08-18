package com.innowise.orderservice.repository.specification;

import com.innowise.orderservice.entity.Order;
import com.innowise.orderservice.entity.OrderStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;

public final class OrderSpecification {

    private OrderSpecification() {}

    public static Specification<Order> createdAtFrom(LocalDateTime from) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.greaterThanOrEqualTo(
                        root.get("createdAt"),
                        from
                );
    }

    public static Specification<Order> createdAtTo(LocalDateTime to) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.lessThanOrEqualTo(
                        root.get("createdAt"),
                        to
                );
    }

    public static Specification<Order> statusIn(List<OrderStatus> statuses) {
        return (root, query, criteriaBuilder) ->
                root.get("status").in(statuses);
    }
}
