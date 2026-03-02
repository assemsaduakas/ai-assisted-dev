package com.epam.orders;

import com.epam.orders.controller.OrderController;
import com.epam.orders.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class OrdersApiApplicationTests {

    @Autowired
    private OrderController orderController;

    @MockBean
    private OrderService orderService;

    @Test
    void contextLoads() {
        assertThat(orderController).isNotNull();
    }

    @Test
    void applicationStartsSuccessfully() {
        assertThat(OrdersApiApplication.class).isNotNull();
    }
}
