package com.innowise.orderservice.repository.specification;

import com.innowise.orderservice.entity.Order;
import com.innowise.orderservice.entity.OrderStatus;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class OrderSpecification {

    public static Specification<Order> deleted(Boolean deleted) {

        return (root, query, criteriaBuilder) ->
                Optional.ofNullable(deleted)
                        .map(value -> criteriaBuilder.equal(root.get("deleted"), value))
                        .orElse(null);
    }

    public static Specification<Order> withUserId(Long userId) {

        return (root, query, criteriaBuilder) ->
                Optional.ofNullable(userId)
                        .map(value -> criteriaBuilder.equal(root.get("userId"), value))
                        .orElse(null);
    }

    public static Specification<Order> createdAfter(LocalDateTime from) {

        return (root, query, criteriaBuilder) ->
                Optional.ofNullable(from)
                        .map(value -> criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), value))
                        .orElse(null);
    }

    public static Specification<Order> createdBefore(LocalDateTime to) {

        return (root, query, criteriaBuilder) ->
                Optional.ofNullable(to)
                        .map(value -> criteriaBuilder.lessThanOrEqualTo(root.get("createdAt"), to))
                        .orElse(null);
    }

    public static Specification<Order> hasStatuses(Set<OrderStatus> statuses) {

        return (root, query, criteriaBuilder) ->
                Optional.ofNullable(statuses)
                        .map(value -> root.get("status").in(value))
                        .orElse(null);
    }
}
