package com.innowise.orderservice.controller;

import com.innowise.orderservice.dto.request.CreateOrderRequest;
import com.innowise.orderservice.dto.request.UpdateOrderRequest;
import com.innowise.orderservice.dto.response.OrderResponse;
import com.innowise.orderservice.entity.OrderStatus;
import com.innowise.orderservice.security.UserPrincipal;
import com.innowise.orderservice.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Set;

import static org.springframework.http.MediaType.*;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PostMapping(consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<OrderResponse> create(
            @Valid @RequestBody CreateOrderRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(orderService.create(request, principal.email()));
    }

    @PreAuthorize("hasAnyRole('USER')")
    @GetMapping(value = "/me/{id}", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<OrderResponse> findCurrentUserOrderById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(orderService.getCurrentUserOrderById(id, principal.email()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(value = "/{id}", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<OrderResponse> getOrderById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(orderService.getById(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(value = "/filtered", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<OrderResponse>> getFiltered(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) LocalDateTime from,
            @RequestParam(required = false) LocalDateTime to,
            @RequestParam(required = false) Set<OrderStatus> statuses,
            @RequestParam(required = false) Boolean deleted,
            Pageable pageable) {
        return ResponseEntity.ok(
                orderService.getFiltered(userId, from, to, statuses, deleted, pageable)
        );
    }

    @PreAuthorize("hasAnyRole('USER')")
    @GetMapping(value = "/me/filtered", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<OrderResponse>> getCurrentUserFiltered(
        @AuthenticationPrincipal UserPrincipal userPrincipal,
        @RequestParam(required = false) LocalDateTime from,
        @RequestParam(required = false) LocalDateTime to,
        @RequestParam(required = false) Set<OrderStatus> statuses,
        Pageable pageable) {
        return ResponseEntity.ok(
                orderService.getFiltered(userPrincipal.userId(), from, to, statuses, false, pageable)
        );
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PutMapping(value = "/{id}", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<OrderResponse> updateOrder(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderRequest request) {
        return ResponseEntity.ok(
                orderService.update(id, userPrincipal.email(), request)
        );
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {
        orderService.delete(id, userPrincipal.userId());

        return ResponseEntity.noContent().build();
    }
}
