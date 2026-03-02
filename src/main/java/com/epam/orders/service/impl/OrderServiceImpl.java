package com.epam.orders.service.impl;

import com.epam.orders.dto.OrderDTO;
import com.epam.orders.entity.Order;
import com.epam.orders.entity.OrderStatus;
import com.epam.orders.exception.DuplicateOrderException;
import com.epam.orders.exception.OrderNotFoundException;
import com.epam.orders.filter.OrderFilter;
import com.epam.orders.mapper.OrderMapper;
import com.epam.orders.repository.OrderRepository;
import com.epam.orders.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    public OrderServiceImpl(OrderRepository orderRepository, OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
    }

    @Override
    public OrderDTO createOrder(OrderDTO orderDTO) {
        log.info("Creating new order with order number: {}", orderDTO.getOrderNumber());

        // Check if order number already exists
        if (orderRepository.findByOrderNumber(orderDTO.getOrderNumber()).isPresent()) {
            throw new DuplicateOrderException("Order with number " + orderDTO.getOrderNumber() + " already exists");
        }

        Order order = orderMapper.toEntity(orderDTO);
        Order savedOrder = orderRepository.save(order);

        log.info("Order created successfully with id: {}", savedOrder.getId());
        return orderMapper.toDTO(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long id) {
        log.info("Fetching order with id: {}", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));

        return orderMapper.toDTO(order);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDTO getOrderByOrderNumber(String orderNumber) {
        log.info("Fetching order with order number: {}", orderNumber);

        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with order number: " + orderNumber));

        return orderMapper.toDTO(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderDTO> getAllOrders(Pageable pageable) {
        log.info("Fetching all orders with pagination. Page: {}, Size: {}", pageable.getPageNumber(), pageable.getPageSize());

        Page<Order> orders = orderRepository.findAll(pageable);
        return orders.map(orderMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderDTO> filterOrders(OrderFilter filter, Pageable pageable) {
        log.info("Filtering orders with filter: {}", filter);

        Page<Order> orders = orderRepository.findAllWithFilters(
                filter.getCustomerName(),
                filter.getStatus(),
                filter.getMinAmount(),
                filter.getMaxAmount(),
                filter.getStartDate(),
                filter.getEndDate(),
                pageable
        );

        return orders.map(orderMapper::toDTO);
    }

    @Override
    public OrderDTO updateOrder(Long id, OrderDTO orderDTO) {
        log.info("Updating order with id: {}", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));

        // Check if new order number is different and already exists
        if (!order.getOrderNumber().equals(orderDTO.getOrderNumber()) &&
            orderRepository.findByOrderNumber(orderDTO.getOrderNumber()).isPresent()) {
            throw new DuplicateOrderException("Order with number " + orderDTO.getOrderNumber() + " already exists");
        }

        orderMapper.updateOrderFromDTO(orderDTO, order);
        Order updatedOrder = orderRepository.save(order);

        log.info("Order updated successfully with id: {}", id);
        return orderMapper.toDTO(updatedOrder);
    }

    @Override
    public void deleteOrder(Long id) {
        log.info("Deleting order with id: {}", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));

        orderRepository.deleteById(id);
        log.info("Order deleted successfully with id: {}", id);
    }

    @Override
    public OrderDTO updateOrderStatus(Long id, String status) {
        log.info("Updating order status for id: {} to: {}", id, status);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));

        try {
            OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
            order.setStatus(orderStatus);

            // If order is being marked as delivered, update completedAt timestamp
            if (orderStatus == OrderStatus.DELIVERED) {
                order.setCompletedAt(LocalDateTime.now());
            }

            Order updatedOrder = orderRepository.save(order);
            log.info("Order status updated successfully for id: {}", id);
            return orderMapper.toDTO(updatedOrder);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid order status: " + status);
        }
    }
}
