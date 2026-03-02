package com.epam.orders.filter;

import com.epam.orders.entity.OrderStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderFilter {

    private String customerName;
    private OrderStatus status;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String customerEmail;

    public boolean isEmpty() {
        return customerName == null &&
               status == null &&
               minAmount == null &&
               maxAmount == null &&
               startDate == null &&
               endDate == null &&
               customerEmail == null;
    }
}
