package com.innowise.orderservice.testdata;

import com.innowise.orderservice.entity.OrderStatus;

import java.math.BigDecimal;

public final class OrderTestConstants {

    public static final Long ORDER_ID = 1L;

    public static final Long USER_ID = 1L;

    public static final Long FIRST_ITEM_ID = 1L;
    public static final Long SECOND_ITEM_ID = 2L;

    public static final String USER_NAME = "Ivan";
    public static final String USER_SURNAME = "Ivanov";
    public static final String USER_EMAIL = "email@test.com";

    public static final String FIRST_ITEM_NAME = "Pizza";
    public static final String SECOND_ITEM_NAME = "Burger";

    public static final BigDecimal FIRST_ITEM_PRICE =
            new BigDecimal("10.00");

    public static final BigDecimal SECOND_ITEM_PRICE =
            new BigDecimal("7.50");

    public static final Integer FIRST_ITEM_QUANTITY = 2;
    public static final Integer SECOND_ITEM_QUANTITY = 3;

    public static final BigDecimal TOTAL_PRICE =
            new BigDecimal("42.50");

    public static final OrderStatus ORDER_STATUS =
            OrderStatus.CREATED;

    public static final boolean NOT_DELETED = false;
    public static final boolean DELETED = true;

    private OrderTestConstants() {
    }
}