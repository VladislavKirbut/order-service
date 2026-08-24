package com.innowise.orderservice.client;

import com.innowise.orderservice.dto.response.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "user-service")
public interface UserServiceClient {

    @GetMapping("/api/v1/users/by-email")
    UserResponse getByEmail(@RequestParam String email);

    @PostMapping("/api/v1/users/by-ids")
    List<UserResponse> getByIds(@RequestBody List<Long> userIds);

    @GetMapping("/api/v1/users/{id}")
    UserResponse getById(@PathVariable Long id);

}
