package com.epam.orders.config;

import com.epam.orders.entity.Order;
import com.epam.orders.entity.OrderItem;
import com.epam.orders.entity.OrderStatus;
import com.epam.orders.repository.OrderRepository;
import com.epam.orders.repository.OrderItemRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Configuration
@Slf4j
public class DataInitializationConfig {

    @Bean
    @Profile("!prod")
    public CommandLineRunner initializeData(OrderRepository orderRepository,
                                           OrderItemRepository orderItemRepository) {
        return args -> {
            log.info("Initializing sample data for development...");

            // Create sample orders
            List<Order> orders = new ArrayList<>();

            Order order1 = Order.builder()
                    .orderNumber("ORD-001")
                    .customerName("John Doe")
                    .customerEmail("john.doe@example.com")
                    .customerPhone("+1-555-0101")
                    .totalAmount(new BigDecimal("299.99"))
                    .status(OrderStatus.DELIVERED)
                    .description("Electronics order")
                    .createdAt(LocalDateTime.now().minusDays(10))
                    .completedAt(LocalDateTime.now().minusDays(5))
                    .build();

            Order order2 = Order.builder()
                    .orderNumber("ORD-002")
                    .customerName("Jane Smith")
                    .customerEmail("jane.smith@example.com")
                    .customerPhone("+1-555-0102")
                    .totalAmount(new BigDecimal("150.50"))
                    .status(OrderStatus.PROCESSING)
                    .description("Clothing order")
                    .createdAt(LocalDateTime.now().minusDays(3))
                    .build();

            Order order3 = Order.builder()
                    .orderNumber("ORD-003")
                    .customerName("Robert Johnson")
                    .customerEmail("robert.j@example.com")
                    .customerPhone("+1-555-0103")
                    .totalAmount(new BigDecimal("85.00"))
                    .status(OrderStatus.PENDING)
                    .description("Books order")
                    .createdAt(LocalDateTime.now().minusHours(5))
                    .build();

            Order order4 = Order.builder()
                    .orderNumber("ORD-004")
                    .customerName("Emily Brown")
                    .customerEmail("emily.brown@example.com")
                    .customerPhone("+1-555-0104")
                    .totalAmount(new BigDecimal("499.99"))
                    .status(OrderStatus.SHIPPED)
                    .description("Furniture order")
                    .createdAt(LocalDateTime.now().minusDays(1))
                    .build();

            orders.addAll(List.of(order1, order2, order3, order4));
            List<Order> savedOrders = orderRepository.saveAll(orders);

            // Create sample order items
            for (int i = 0; i < savedOrders.size(); i++) {
                Order order = savedOrders.get(i);
                List<OrderItem> items = new ArrayList<>();

                for (int j = 1; j <= 2; j++) {
                    OrderItem item = OrderItem.builder()
                            .order(order)
                            .productName("Product " + (i + 1) + " - Item " + j)
                            .quantity(j)
                            .unitPrice(new BigDecimal(50 * (i + 1)))
                            .totalPrice(new BigDecimal(50 * (i + 1) * j))
                            .description("Description for product " + (i + 1) + " item " + j)
                            .build();
                    items.add(item);
                }

                orderItemRepository.saveAll(items);
            }

            log.info("Sample data initialization completed!");
        };
    }
}
