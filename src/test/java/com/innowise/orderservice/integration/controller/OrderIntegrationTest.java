package com.innowise.orderservice.integration.controller;

import com.innowise.orderservice.dto.request.CreateOrderItemRequest;
import com.innowise.orderservice.dto.request.CreateOrderRequest;
import com.innowise.orderservice.dto.response.UserResponse;
import com.innowise.orderservice.entity.Item;
import com.innowise.orderservice.entity.Order;
import com.innowise.orderservice.entity.OrderStatus;
import com.innowise.orderservice.integration.AbstractIntegrationTest;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OrderIntegrationTest extends AbstractIntegrationTest {

    private static final Long USER_ID = 1L;
    private static final String USER_EMAIL = "ivan@test.com";

    @Autowired
    private SecretKey secretKey;

    private UserResponse user() {
        return UserResponse.builder()
                .id(USER_ID)
                .name("Ivan")
                .surname("Ivanov")
                .email(USER_EMAIL)
                .active(true)
                .build();
    }

    private Item createItem(String name, String price) {
        return itemRepository.save(
                Item.builder()
                        .name(name)
                        .price(new BigDecimal(price))
                        .build()
        );
    }

    private Order createOrder(Long userId) {
        return orderRepository.save(
                Order.builder()
                        .userId(userId)
                        .status(OrderStatus.CREATED)
                        .totalPrice(new BigDecimal("20.00"))
                        .deleted(false)
                        .build()
        );
    }

    private String token(Long userId, String email, String role) {
        return Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .claim("roles", List.of(role))
                .issuer("test-issuer")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3_600_000))
                .signWith(secretKey)
                .compact();
    }

    @Test
    @Transactional
    void shouldCreateOrderSuccessfully() throws Exception {

        when(userServiceClient.getByEmail(USER_EMAIL)).thenReturn(user());

        Item pizza = createItem("Pizza", "10.00");
        Item burger = createItem("Burger", "15.00");

        CreateOrderRequest request = new CreateOrderRequest(
                List.of(
                        new CreateOrderItemRequest(pizza.getId(), 2),
                        new CreateOrderItemRequest(burger.getId(), 1)
                )
        );

        mockMvc.perform(post("/api/v1/orders")
                        .header("Authorization",
                                "Bearer " + token(USER_ID, USER_EMAIL, "ROLE_USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(USER_ID))
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andExpect(jsonPath("$.totalPrice").value(35.00))
                .andExpect(jsonPath("$.items.length()").value(2));

        assertThat(orderRepository.count()).isOne();

        Order order = orderRepository.findAll().getFirst();

        assertThat(order.getUserId()).isEqualTo(USER_ID);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CREATED);
        assertThat(order.getTotalPrice()).isEqualByComparingTo("35.00");
        assertThat(order.getItems()).hasSize(2);
    }

    @Test
    void shouldReturnNotFoundWhenItemDoesNotExist() throws Exception {

        when(userServiceClient.getByEmail(USER_EMAIL)).thenReturn(user());

        CreateOrderRequest request = new CreateOrderRequest(
                List.of(new CreateOrderItemRequest(999L, 2))
        );

        mockMvc.perform(post("/api/v1/orders")
                        .header("Authorization",
                                "Bearer " + token(USER_ID, USER_EMAIL, "ROLE_USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isNotFound());

        assertThat(orderRepository.count()).isZero();
    }

    @Test
    void shouldReturnCurrentUserOrderById() throws Exception {

        when(userServiceClient.getByEmail(USER_EMAIL)).thenReturn(user());

        Order order = createOrder(USER_ID);

        mockMvc.perform(get("/api/v1/orders/me/{id}", order.getId())
                        .header("Authorization",
                                "Bearer " + token(USER_ID, USER_EMAIL, "ROLE_USER"))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId()))
                .andExpect(jsonPath("$.userId").value(USER_ID))
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andExpect(jsonPath("$.totalPrice").value(20.00));
    }

    @Test
    void shouldReturnNotFoundWhenUserRequestsAnotherUsersOrder() throws Exception {

        when(userServiceClient.getByEmail(USER_EMAIL)).thenReturn(user());

        Order order = createOrder(999L);

        mockMvc.perform(get("/api/v1/orders/me/{id}", order.getId())
                        .header("Authorization",
                                "Bearer " + token(USER_ID, USER_EMAIL, "ROLE_USER"))
                )
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldAllowAdminToGetOrderById() throws Exception {

        when(userServiceClient.getById(USER_ID)).thenReturn(user());

        Order order = createOrder(USER_ID);

        mockMvc.perform(get("/api/v1/orders/{id}", order.getId())
                        .header("Authorization",
                                "Bearer " + token(USER_ID, "admin@test.com", "ROLE_ADMIN"))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId()))
                .andExpect(jsonPath("$.userId").value(USER_ID));
    }

    @Test
    void shouldForbidUserFromGettingOrderById() throws Exception {

        Order order = createOrder(USER_ID);

        mockMvc.perform(get("/api/v1/orders/{id}", order.getId())
                        .header("Authorization",
                                "Bearer " + token(USER_ID, USER_EMAIL, "ROLE_USER"))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnUnauthorizedWithoutToken() throws Exception {

        mockMvc.perform(get("/api/v1/orders/me/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldDeleteOrderSuccessfully() throws Exception {

        Order order = createOrder(USER_ID);

        mockMvc.perform(delete("/api/v1/orders/{id}", order.getId())
                        .header("Authorization",
                                "Bearer " + token(USER_ID, USER_EMAIL, "ROLE_USER"))
                )
                .andExpect(status().isNoContent());

        Order deleted = orderRepository.findById(order.getId()).orElseThrow();

        assertThat(deleted.isDeleted()).isTrue();
    }
}