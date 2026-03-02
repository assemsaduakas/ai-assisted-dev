package com.epam.orders.dto;

import com.epam.orders.entity.OrderStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDTO {

    private Long id;

    @NotBlank(message = "Order number is required")
    @Size(max = 50, message = "Order number must be at most 50 characters")
    private String orderNumber;

    @NotBlank(message = "Customer name is required")
    @Size(min = 1, max = 100, message = "Customer name must be between 1 and 100 characters")
    private String customerName;

    @NotBlank(message = "Customer email is required")
    @Email(message = "Customer email should be valid")
    private String customerEmail;

    @NotBlank(message = "Customer phone is required")
    @Size(min = 5, max = 20, message = "Customer phone must be between 5 and 20 characters")
    private String customerPhone;

    @NotNull(message = "Total amount is required")
    @DecimalMin(value = "0.01", message = "Total amount must be greater than 0")
    private BigDecimal totalAmount;

    @NotNull(message = "Status is required")
    private OrderStatus status;

    @Size(max = 500, message = "Description must be at most 500 characters")
    private String description;

    @Valid
    private List<OrderItemDTO> items;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime completedAt;
}
