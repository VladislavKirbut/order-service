package com.innowise.orderservice.client;

import com.innowise.orderservice.dto.response.UserResponse;
import com.innowise.orderservice.exception.UserServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserClientService {

    private final UserServiceClient userServiceClient;

    @CircuitBreaker(
            name = "userService",
            fallbackMethod = "getByEmailFallback"
    )
    public UserResponse getByEmail(String email) {
        return userServiceClient.getByEmail(email);
    }

    public UserResponse getByEmailFallback(
            String email,
            Throwable throwable
    ) {
        throw new UserServiceUnavailableException();
    }

    @CircuitBreaker(
            name = "userService",
            fallbackMethod = "getByIdsFallback"
    )
    public List<UserResponse> getByIds(List<Long> userIds) {
        return userServiceClient.getByIds(userIds);
    }

    public List<UserResponse> getByIdsFallback(
            List<Long> userIds,
            Throwable ex) {
        throw new UserServiceUnavailableException();
    }

    @CircuitBreaker(
            name = "userService",
            fallbackMethod = "getByIdFallback"
    )
    public UserResponse getById(Long userId) {
        return userServiceClient.getById(userId);
    }

    public UserResponse getByIdFallback(
            Long userId,
            Throwable ex
    ) {
        throw new UserServiceUnavailableException();
    }
}
