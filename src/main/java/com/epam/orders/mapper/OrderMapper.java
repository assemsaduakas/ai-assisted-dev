package com.epam.orders.mapper;

import com.epam.orders.dto.OrderDTO;
import com.epam.orders.dto.OrderItemDTO;
import com.epam.orders.entity.Order;
import com.epam.orders.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    OrderDTO toDTO(Order order);

    Order toEntity(OrderDTO orderDTO);

    OrderItemDTO toItemDTO(OrderItem orderItem);

    OrderItem toItemEntity(OrderItemDTO orderItemDTO);

    void updateOrderFromDTO(OrderDTO orderDTO, @MappingTarget Order order);
}
