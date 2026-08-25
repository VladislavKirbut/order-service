package com.innowise.orderservice.service;

import com.innowise.orderservice.client.UserClientService;
import com.innowise.orderservice.dto.request.CreateOrderItemRequest;
import com.innowise.orderservice.dto.request.CreateOrderRequest;
import com.innowise.orderservice.dto.request.UpdateOrderRequest;
import com.innowise.orderservice.dto.response.OrderResponse;
import com.innowise.orderservice.dto.response.UserResponse;
import com.innowise.orderservice.entity.Item;
import com.innowise.orderservice.entity.Order;
import com.innowise.orderservice.exception.ItemNotFoundException;
import com.innowise.orderservice.exception.OrderNotFoundException;
import com.innowise.orderservice.mapper.OrderMapper;
import com.innowise.orderservice.repository.ItemRepository;
import com.innowise.orderservice.repository.OrderRepository;
import com.innowise.orderservice.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.innowise.orderservice.testdata.OrderTestConstants.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private UserClientService userClientService;

    @InjectMocks
    private OrderServiceImpl orderService;

    private UserResponse userResponse;

    private Item firstItem;
    private Item secondItem;

    private Order order;

    private CreateOrderRequest createRequest;
    private UpdateOrderRequest updateRequest;

    private OrderResponse orderResponse;

    @BeforeEach
    void setUp() {

        userResponse = UserResponse.builder()
                .id(USER_ID)
                .name(USER_NAME)
                .surname(USER_SURNAME)
                .email(USER_EMAIL)
                .active(true)
                .build();

        firstItem = Item.builder()
                .id(FIRST_ITEM_ID)
                .name(FIRST_ITEM_NAME)
                .price(FIRST_ITEM_PRICE)
                .build();

        secondItem = Item.builder()
                .id(SECOND_ITEM_ID)
                .name(SECOND_ITEM_NAME)
                .price(SECOND_ITEM_PRICE)
                .build();

        order = Order.builder()
                .id(ORDER_ID)
                .userId(USER_ID)
                .status(ORDER_STATUS)
                .totalPrice(TOTAL_PRICE)
                .deleted(NOT_DELETED)
                .build();

        CreateOrderItemRequest firstItemRequest = new CreateOrderItemRequest(
                FIRST_ITEM_ID,
                FIRST_ITEM_QUANTITY
        );

        CreateOrderItemRequest secondItemRequest = new CreateOrderItemRequest(
                SECOND_ITEM_ID,
                SECOND_ITEM_QUANTITY
        );

        createRequest = new CreateOrderRequest(
                List.of(
                        firstItemRequest,
                        secondItemRequest
                )
        );

        updateRequest = UpdateOrderRequest.builder()
                .items(List.of(
                        firstItemRequest,
                        secondItemRequest
                ))
                .build();

        orderResponse = OrderResponse.builder()
                .id(ORDER_ID)
                .userId(USER_ID)
                .status(ORDER_STATUS.name())
                .totalPrice(TOTAL_PRICE)
                .user(userResponse)
                .build();
    }

    @Nested
    class CreateTests {

        @Test
        void shouldCreateOrderSuccessfully() {

            when(userClientService.getByEmail(USER_EMAIL)).thenReturn(userResponse);
            when(itemRepository.findById(FIRST_ITEM_ID)).thenReturn(Optional.of(firstItem));
            when(itemRepository.findById(SECOND_ITEM_ID)).thenReturn(Optional.of(secondItem));
            when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(orderMapper.toResponse(any(Order.class), eq(userResponse))).thenReturn(orderResponse);

            OrderResponse result = orderService.create(createRequest, USER_EMAIL);

            assertThat(result).isEqualTo(orderResponse);

            verify(userClientService).getByEmail(USER_EMAIL);
            verify(itemRepository).findById(FIRST_ITEM_ID);
            verify(itemRepository).findById(SECOND_ITEM_ID);
            verify(orderRepository).save(any(Order.class));
            verify(orderMapper).toResponse(any(Order.class), eq(userResponse));
            verifyNoMoreInteractions(userClientService, itemRepository, orderRepository, orderMapper);
        }

        @Test
        void shouldThrowExceptionWhenItemNotFound() {

            when(userClientService.getByEmail(USER_EMAIL)).thenReturn(userResponse);
            when(itemRepository.findById(FIRST_ITEM_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> orderService.create(createRequest, USER_EMAIL))
                    .isInstanceOf(ItemNotFoundException.class)
                    .hasMessage("Item with id: " + FIRST_ITEM_ID + " not found");

            verify(userClientService).getByEmail(USER_EMAIL);
            verify(itemRepository).findById(FIRST_ITEM_ID);
            verifyNoInteractions(orderRepository, orderMapper);
            verifyNoMoreInteractions(userClientService, itemRepository);
        }
    }

    @Nested
    class GetByIdTests {

        @Test
        void shouldReturnOrderById() {

            when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));
            when(userClientService.getById(USER_ID)).thenReturn(userResponse);
            when(orderMapper.toResponse(order, userResponse)).thenReturn(orderResponse);

            OrderResponse result = orderService.getById(ORDER_ID);

            assertThat(result).isEqualTo(orderResponse);

            verify(orderRepository).findById(ORDER_ID);
            verify(userClientService).getById(USER_ID);
            verify(orderMapper).toResponse(order, userResponse);
            verifyNoMoreInteractions(orderRepository, userClientService, orderMapper);
            verifyNoInteractions(itemRepository);
        }

        @Test
        void shouldThrowExceptionWhenOrderNotFound() {

            when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> orderService.getById(ORDER_ID))
                    .isInstanceOf(OrderNotFoundException.class)
                    .hasMessage("Order with id: " + ORDER_ID + " not found");

            verify(orderRepository).findById(ORDER_ID);
            verifyNoInteractions(userClientService, itemRepository, orderMapper);
            verifyNoMoreInteractions(orderRepository);
        }
    }

    @Nested
    class GetCurrentUserOrderByIdTests {

        @Test
        void shouldReturnCurrentUserOrder() {

            when(userClientService.getByEmail(USER_EMAIL)).thenReturn(userResponse);
            when(orderRepository.findByIdAndUserIdAndDeletedFalse(ORDER_ID, USER_ID))
                    .thenReturn(Optional.of(order));
            when(orderMapper.toResponse(order, userResponse)).thenReturn(orderResponse);

            OrderResponse result = orderService.getCurrentUserOrderById(ORDER_ID, USER_EMAIL);

            assertThat(result).isEqualTo(orderResponse);

            verify(userClientService).getByEmail(USER_EMAIL);
            verify(orderRepository).findByIdAndUserIdAndDeletedFalse(ORDER_ID, USER_ID);
            verify(orderMapper).toResponse(order, userResponse);
            verifyNoMoreInteractions(userClientService, orderRepository, orderMapper);
            verifyNoInteractions(itemRepository);
        }

        @Test
        void shouldThrowExceptionWhenOrderNotFound() {

            when(userClientService.getByEmail(USER_EMAIL)).thenReturn(userResponse);
            when(orderRepository.findByIdAndUserIdAndDeletedFalse(ORDER_ID, USER_ID))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> orderService.getCurrentUserOrderById(ORDER_ID, USER_EMAIL))
                    .isInstanceOf(OrderNotFoundException.class)
                    .hasMessage("Order with id: " + ORDER_ID + " not found");

            verify(userClientService).getByEmail(USER_EMAIL);
            verify(orderRepository).findByIdAndUserIdAndDeletedFalse(ORDER_ID, USER_ID);
            verifyNoInteractions(itemRepository, orderMapper);
            verifyNoMoreInteractions(userClientService, orderRepository);
        }
    }

    @Nested
    class GetFilteredTests {

        @Test
        void shouldReturnFilteredOrdersPage() {

            Pageable pageable = PageRequest.of(0, 10);
            Page<Order> orders = new PageImpl<>(List.of(order));

            when(orderRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(orders);
            when(userClientService.getByIds(List.of(USER_ID))).thenReturn(List.of(userResponse));
            when(orderMapper.toResponse(order, userResponse)).thenReturn(orderResponse);

            Page<OrderResponse> result = orderService.getFiltered(
                            USER_ID,
                            null,
                            null,
                            Set.of(ORDER_STATUS),
                            false,
                            pageable
                    );

            assertThat(result).hasSize(1);
            verify(orderRepository).findAll(any(Specification.class), eq(pageable));
            verify(userClientService).getByIds(List.of(USER_ID));
            verify(orderMapper).toResponse(order, userResponse);
            verifyNoMoreInteractions(orderRepository, userClientService, orderMapper);
            verifyNoInteractions(itemRepository);
        }
    }

    @Nested
    class UpdateTests {

        @Test
        void shouldUpdateOrderSuccessfully() {

            when(userClientService.getByEmail(USER_EMAIL)).thenReturn(userResponse);
            when(orderRepository.findByIdAndUserIdAndDeletedFalse(ORDER_ID, USER_ID))
                    .thenReturn(Optional.of(order));
            when(itemRepository.findById(FIRST_ITEM_ID)).thenReturn(Optional.of(firstItem));
            when(itemRepository.findById(SECOND_ITEM_ID)).thenReturn(Optional.of(secondItem));
            when(orderRepository.save(order)).thenReturn(order);
            when(orderMapper.toResponse(order, userResponse)).thenReturn(orderResponse);

            OrderResponse result = orderService.update(
                            ORDER_ID,
                            USER_EMAIL,
                            updateRequest
                    );

            assertThat(result).isEqualTo(orderResponse);
            assertThat(order.getTotalPrice()).isEqualByComparingTo(TOTAL_PRICE);
            assertThat(order.getItems()).hasSize(2);

            verify(userClientService).getByEmail(USER_EMAIL);
            verify(orderRepository).findByIdAndUserIdAndDeletedFalse(ORDER_ID, USER_ID);
            verify(itemRepository).findById(FIRST_ITEM_ID);
            verify(itemRepository).findById(SECOND_ITEM_ID);
            verify(orderRepository).save(order);
            verify(orderMapper).toResponse(order, userResponse);
            verifyNoMoreInteractions(userClientService, orderRepository, itemRepository, orderMapper);
        }

        @Test
        void shouldThrowExceptionWhenOrderNotFound() {

            when(userClientService.getByEmail(USER_EMAIL)).thenReturn(userResponse);
            when(orderRepository.findByIdAndUserIdAndDeletedFalse(ORDER_ID, USER_ID))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> orderService.update(ORDER_ID, USER_EMAIL, updateRequest))
                    .isInstanceOf(OrderNotFoundException.class)
                    .hasMessage("Order with id: " + ORDER_ID + " not found");

            verify(userClientService).getByEmail(USER_EMAIL);
            verify(orderRepository).findByIdAndUserIdAndDeletedFalse(ORDER_ID, USER_ID);
            verifyNoInteractions(itemRepository, orderMapper);
            verifyNoMoreInteractions(userClientService, orderRepository);
        }

        @Test
        void shouldThrowExceptionWhenItemNotFound() {

            when(userClientService.getByEmail(USER_EMAIL)).thenReturn(userResponse);
            when(orderRepository.findByIdAndUserIdAndDeletedFalse(ORDER_ID, USER_ID))
                    .thenReturn(Optional.of(order));
            when(itemRepository.findById(FIRST_ITEM_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> orderService.update(ORDER_ID, USER_EMAIL, updateRequest))
                    .isInstanceOf(ItemNotFoundException.class)
                    .hasMessage("Item with id: " + FIRST_ITEM_ID + " not found");

            verify(userClientService).getByEmail(USER_EMAIL);
            verify(orderRepository).findByIdAndUserIdAndDeletedFalse(ORDER_ID, USER_ID);
            verify(itemRepository).findById(FIRST_ITEM_ID);
            verifyNoInteractions(orderMapper);
            verifyNoMoreInteractions(userClientService, orderRepository, itemRepository);
        }
    }

    @Nested
    class DeleteTests {

        @Test
        void shouldDeleteOrder() {

            when(orderRepository.findByIdAndUserIdAndDeletedFalse(ORDER_ID, USER_ID))
                    .thenReturn(Optional.of(order));

            orderService.delete(ORDER_ID, USER_ID);

            assertThat(order.isDeleted()).isTrue();

            verify(orderRepository).findByIdAndUserIdAndDeletedFalse(ORDER_ID, USER_ID);
            verifyNoMoreInteractions(orderRepository);
            verifyNoInteractions(userClientService, itemRepository, orderMapper);
        }

        @Test
        void shouldThrowExceptionWhenOrderNotFound() {

            when(orderRepository.findByIdAndUserIdAndDeletedFalse(ORDER_ID, USER_ID))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> orderService.delete(ORDER_ID, USER_ID))
                    .isInstanceOf(OrderNotFoundException.class)
                    .hasMessage("Order with id: " + ORDER_ID + " not found");

            verify(orderRepository).findByIdAndUserIdAndDeletedFalse(ORDER_ID, USER_ID);
            verifyNoInteractions(userClientService, itemRepository, orderMapper);
            verifyNoMoreInteractions(orderRepository);
        }
    }
}