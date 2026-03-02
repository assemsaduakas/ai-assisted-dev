package com.epam.orders.service;

import com.epam.orders.dto.OrderDTO;
import com.epam.orders.filter.OrderFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {

    OrderDTO createOrder(OrderDTO orderDTO);

    OrderDTO getOrderById(Long id);

    OrderDTO getOrderByOrderNumber(String orderNumber);

    Page<OrderDTO> getAllOrders(Pageable pageable);

    Page<OrderDTO> filterOrders(OrderFilter filter, Pageable pageable);

    OrderDTO updateOrder(Long id, OrderDTO orderDTO);

    void deleteOrder(Long id);

    OrderDTO updateOrderStatus(Long id, String status);
}
