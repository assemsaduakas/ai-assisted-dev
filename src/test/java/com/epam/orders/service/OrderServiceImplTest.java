package com.epam.orders.service;

import com.epam.orders.dto.OrderDTO;
import com.epam.orders.entity.Order;
import com.epam.orders.entity.OrderStatus;
import com.epam.orders.exception.DuplicateOrderException;
import com.epam.orders.exception.OrderNotFoundException;
import com.epam.orders.filter.OrderFilter;
import com.epam.orders.mapper.OrderMapper;
import com.epam.orders.repository.OrderRepository;
import com.epam.orders.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderMapper orderMapper;

    private OrderServiceImpl orderService;

    @Captor
    private ArgumentCaptor<Order> orderCaptor;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl(orderRepository, orderMapper);
    }

    private Order sampleOrder() {
        return Order.builder()
                .id(1L)
                .orderNumber("ORD-100")
                .customerName("Alice")
                .customerEmail("alice@example.com")
                .customerPhone("12345")
                .totalAmount(new BigDecimal("99.99"))
                .status(OrderStatus.PENDING)
                .description("Sample")
                .createdAt(LocalDateTime.now())
                .build();
    }

    private OrderDTO sampleOrderDTO() {
        return OrderDTO.builder()
                .id(1L)
                .orderNumber("ORD-100")
                .customerName("Alice")
                .customerEmail("alice@example.com")
                .customerPhone("12345")
                .totalAmount(new BigDecimal("99.99"))
                .status(OrderStatus.PENDING)
                .description("Sample")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createOrder_successful() {
        OrderDTO dto = sampleOrderDTO();
        Order entity = sampleOrder();
        Order saved = sampleOrder();
        saved.setId(42L);
        OrderDTO returnedDto = sampleOrderDTO();
        returnedDto.setId(42L);

        when(orderRepository.findByOrderNumber(dto.getOrderNumber())).thenReturn(Optional.empty());
        when(orderMapper.toEntity(dto)).thenReturn(entity);
        when(orderRepository.save(entity)).thenReturn(saved);
        when(orderMapper.toDTO(saved)).thenReturn(returnedDto);

        OrderDTO result = orderService.createOrder(dto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(42L);
        verify(orderRepository).save(entity);
    }

    @Test
    void createOrder_duplicateThrows() {
        OrderDTO dto = sampleOrderDTO();
        Order existing = sampleOrder();

        when(orderRepository.findByOrderNumber(dto.getOrderNumber())).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> orderService.createOrder(dto))
                .isInstanceOf(DuplicateOrderException.class)
                .hasMessageContaining("already exists");

        verify(orderRepository, never()).save(any());
    }

    @Test
    void getOrderById_success() {
        Order order = sampleOrder();
        OrderDTO dto = sampleOrderDTO();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderMapper.toDTO(order)).thenReturn(dto);

        OrderDTO result = orderService.getOrderById(1L);
        assertThat(result).isEqualTo(dto);
    }

    @Test
    void getOrderById_notFound() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> orderService.getOrderById(1L))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void getOrderByOrderNumber_success() {
        Order order = sampleOrder();
        OrderDTO dto = sampleOrderDTO();

        when(orderRepository.findByOrderNumber("ORD-100")).thenReturn(Optional.of(order));
        when(orderMapper.toDTO(order)).thenReturn(dto);

        OrderDTO result = orderService.getOrderByOrderNumber("ORD-100");
        assertThat(result).isEqualTo(dto);
    }

    @Test
    void getOrderByOrderNumber_notFound() {
        when(orderRepository.findByOrderNumber("ORD-100")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> orderService.getOrderByOrderNumber("ORD-100"))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    void getAllOrders_pagination() {
        Order order = sampleOrder();
        OrderDTO dto = sampleOrderDTO();

        Pageable pageable = PageRequest.of(0, 5);
        Page<Order> page = new PageImpl<>(Collections.singletonList(order));
        when(orderRepository.findAll(pageable)).thenReturn(page);
        when(orderMapper.toDTO(order)).thenReturn(dto);

        Page<OrderDTO> result = orderService.getAllOrders(pageable);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0)).isEqualTo(dto);
    }

    @Test
    void filterOrders_forwardsParameters() {
        Order order = sampleOrder();
        OrderDTO dto = sampleOrderDTO();
        Pageable pageable = PageRequest.of(1, 10);
        OrderFilter filter = OrderFilter.builder()
                .customerName("Alice")
                .status(OrderStatus.PENDING)
                .minAmount(new BigDecimal("10"))
                .maxAmount(new BigDecimal("200"))
                .startDate(LocalDateTime.now().minusDays(1))
                .endDate(LocalDateTime.now().plusDays(1))
                .build();

        Page<Order> page = new PageImpl<>(Collections.singletonList(order));
        when(orderRepository.findAllWithFilters(
                eq(filter.getCustomerName()),
                eq(filter.getStatus()),
                eq(filter.getMinAmount()),
                eq(filter.getMaxAmount()),
                eq(filter.getStartDate()),
                eq(filter.getEndDate()),
                eq(pageable)
        )).thenReturn(page);
        when(orderMapper.toDTO(order)).thenReturn(dto);

        Page<OrderDTO> result = orderService.filterOrders(filter, pageable);
        assertThat(result.getContent()).containsExactly(dto);
    }

    @Test
    void updateOrder_successful() {
        Order existing = sampleOrder();
        OrderDTO dto = sampleOrderDTO();
        dto.setCustomerName("Bob"); // new name

        when(orderRepository.findById(1L)).thenReturn(Optional.of(existing));
        // mapper will modify the same entity
        doAnswer(invocation -> null).when(orderMapper).updateOrderFromDTO(eq(dto), eq(existing));
        when(orderRepository.save(existing)).thenReturn(existing);
        when(orderMapper.toDTO(existing)).thenReturn(dto);

        OrderDTO result = orderService.updateOrder(1L, dto);
        assertThat(result).isEqualTo(dto);
        verify(orderMapper).updateOrderFromDTO(dto, existing);
    }

    @Test
    void updateOrder_notFound() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> orderService.updateOrder(1L, sampleOrderDTO()))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    void updateOrder_duplicateOrderNumberThrows() {
        Order existing = sampleOrder();
        OrderDTO dto = sampleOrderDTO();
        dto.setOrderNumber("NEW");
        Order other = sampleOrder();
        other.setId(2L);
        other.setOrderNumber("NEW");

        when(orderRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(orderRepository.findByOrderNumber("NEW")).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> orderService.updateOrder(1L, dto))
                .isInstanceOf(DuplicateOrderException.class);
    }

    @Test
    void updateOrder_changeNumberSuccessful() {
        Order existing = sampleOrder();
        OrderDTO dto = sampleOrderDTO();
        dto.setOrderNumber("ORD-200"); // new number

        when(orderRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(orderRepository.findByOrderNumber("ORD-200")).thenReturn(Optional.empty());
        doAnswer(invocation -> null).when(orderMapper).updateOrderFromDTO(eq(dto), eq(existing));
        when(orderRepository.save(existing)).thenReturn(existing);
        when(orderMapper.toDTO(existing)).thenReturn(dto);

        OrderDTO result = orderService.updateOrder(1L, dto);
        assertThat(result.getOrderNumber()).isEqualTo("ORD-200");
        verify(orderMapper).updateOrderFromDTO(dto, existing);
    }

    @Test
    void deleteOrder_successful() {
        Order existing = sampleOrder();
        when(orderRepository.findById(1L)).thenReturn(Optional.of(existing));
        doNothing().when(orderRepository).deleteById(1L);

        orderService.deleteOrder(1L);
        verify(orderRepository).deleteById(1L);
    }

    @Test
    void deleteOrder_notFound() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> orderService.deleteOrder(1L))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    void updateOrderStatus_successfulDelivered() {
        Order existing = sampleOrder();
        existing.setStatus(OrderStatus.SHIPPED);
        existing.setCompletedAt(null);
        Order updated = sampleOrder();
        updated.setStatus(OrderStatus.DELIVERED);
        updated.setCompletedAt(LocalDateTime.now());
        OrderDTO dto = sampleOrderDTO();
        dto.setStatus(OrderStatus.DELIVERED);
        dto.setCompletedAt(updated.getCompletedAt());

        when(orderRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(orderRepository.save(existing)).thenReturn(updated);
        when(orderMapper.toDTO(updated)).thenReturn(dto);

        OrderDTO result = orderService.updateOrderStatus(1L, "delivered");
        assertThat(result.getStatus()).isEqualTo(OrderStatus.DELIVERED);
        assertThat(result.getCompletedAt()).isNotNull();
    }

    @Test
    void updateOrderStatus_nonDeliveredDoesNotSetCompletedAt() {
        Order existing = sampleOrder();
        existing.setStatus(OrderStatus.PENDING);
        existing.setCompletedAt(null);
        Order updated = sampleOrder();
        updated.setStatus(OrderStatus.SHIPPED);
        updated.setCompletedAt(null);
        OrderDTO dto = sampleOrderDTO();
        dto.setStatus(OrderStatus.SHIPPED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(orderRepository.save(existing)).thenReturn(updated);
        when(orderMapper.toDTO(updated)).thenReturn(dto);

        OrderDTO result = orderService.updateOrderStatus(1L, "shipped");
        assertThat(result.getStatus()).isEqualTo(OrderStatus.SHIPPED);
        assertThat(result.getCompletedAt()).isNull();
    }

    @Test
    void updateOrderStatus_notFound() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> orderService.updateOrderStatus(1L, "PENDING"))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    void updateOrderStatus_invalidStatus() {
        Order existing = sampleOrder();
        when(orderRepository.findById(1L)).thenReturn(Optional.of(existing));
        assertThatThrownBy(() -> orderService.updateOrderStatus(1L, "foo"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid order status");
    }
}
