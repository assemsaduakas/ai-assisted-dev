package com.epam.orders.controller;

import com.epam.orders.dto.OrderDTO;
import com.epam.orders.dto.PageResponseDTO;
import com.epam.orders.entity.OrderStatus;
import com.epam.orders.filter.OrderFilter;
import com.epam.orders.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Order Management", description = "API for managing orders with pagination and filtering")
@Slf4j
public class OrderController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "orderNumber", "customerName", "customerEmail",
            "totalAmount", "status", "createdAt", "updatedAt", "completedAt"
    );

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @Operation(summary = "Create a new order", description = "Creates a new order with the provided details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Order created successfully",
                    content = @Content(schema = @Schema(implementation = OrderDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "409", description = "Order number already exists")
    })
    public ResponseEntity<OrderDTO> createOrder(@Valid @RequestBody OrderDTO orderDTO) {
        log.info("POST /api/v1/orders - Creating new order");
        OrderDTO createdOrder = orderService.createOrder(orderDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID", description = "Retrieves a single order by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order found",
                    content = @Content(schema = @Schema(implementation = OrderDTO.class))),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long id) {
        log.info("GET /api/v1/orders/{} - Fetching order by ID", id);
        OrderDTO order = orderService.getOrderById(id);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/number/{orderNumber}")
    @Operation(summary = "Get order by order number", description = "Retrieves a single order by its order number")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order found",
                    content = @Content(schema = @Schema(implementation = OrderDTO.class))),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public ResponseEntity<OrderDTO> getOrderByNumber(@PathVariable String orderNumber) {
        log.info("GET /api/v1/orders/number/{} - Fetching order by order number", orderNumber);
        OrderDTO order = orderService.getOrderByOrderNumber(orderNumber);
        return ResponseEntity.ok(order);
    }

    @GetMapping
    @Operation(summary = "Get all orders with pagination and filtering",
            description = "Retrieves orders with pagination (page 1-indexed, limit max 100) and optional filters: status, dateRange (startDate/endDate), amount (minAmount/maxAmount). Response includes offset = (page-1)*limit.")
    @ApiResponse(responseCode = "200", description = "List of orders",
            content = @Content(schema = @Schema(implementation = PageResponseDTO.class)))
    public ResponseEntity<PageResponseDTO<OrderDTO>> getAllOrders(
            @Parameter(description = "Page number (1-indexed)", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Page size (max 100)", example = "10")
            @RequestParam(defaultValue = "10") int limit,
            @Parameter(description = "Sort by field", example = "createdAt")
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction", example = "DESC")
            @RequestParam(defaultValue = "DESC") String sortDirection,
            @Parameter(description = "Filter by order status")
            @RequestParam(required = false) OrderStatus status,
            @Parameter(description = "Filter orders created on or after this date (ISO format)", example = "2025-01-01T00:00:00")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "Filter orders created on or before this date (ISO format)", example = "2026-01-01T00:00:00")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @Parameter(description = "Minimum total amount filter", example = "10.00")
            @RequestParam(required = false) BigDecimal minAmount,
            @Parameter(description = "Maximum total amount filter", example = "500.00")
            @RequestParam(required = false) BigDecimal maxAmount) {

        if (page < 1) {
            throw new IllegalArgumentException("page must be at least 1");
        }
        if (limit < 1) {
            throw new IllegalArgumentException("limit must be at least 1");
        }
        if (limit > 100) {
            throw new IllegalArgumentException("limit must not exceed 100");
        }
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sortBy field: '" + sortBy + "'. Allowed: " + ALLOWED_SORT_FIELDS);
        }
        if (minAmount != null && maxAmount != null && minAmount.compareTo(maxAmount) > 0) {
            throw new IllegalArgumentException("minAmount must not be greater than maxAmount");
        }
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must not be after endDate");
        }

        log.info("GET /api/v1/orders - Fetching orders. Page: {}, Limit: {}, SortBy: {}, Direction: {}, Status: {}, StartDate: {}, EndDate: {}, MinAmount: {}, MaxAmount: {}",
                page, limit, sortBy, sortDirection, status, startDate, endDate, minAmount, maxAmount);

        Sort.Direction direction = Sort.Direction.fromString(sortDirection);
        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by(direction, sortBy));

        OrderFilter filter = OrderFilter.builder()
                .status(status)
                .startDate(startDate)
                .endDate(endDate)
                .minAmount(minAmount)
                .maxAmount(maxAmount)
                .build();

        Page<OrderDTO> orders = orderService.filterOrders(filter, pageable);
        return ResponseEntity.ok(PageResponseDTO.fromPage(orders));
    }

    @GetMapping("/search")
    @Operation(summary = "Search and filter orders",
            description = "Searches and filters orders based on multiple criteria with pagination")
    @ApiResponse(responseCode = "200", description = "Filtered list of orders",
            content = @Content(schema = @Schema(implementation = PageResponseDTO.class)))
    public ResponseEntity<PageResponseDTO<OrderDTO>> searchOrders(
            @Parameter(description = "Customer name filter")
            @RequestParam(required = false) String customerName,
            @Parameter(description = "Order status filter")
            @RequestParam(required = false) OrderStatus status,
            @Parameter(description = "Minimum order amount")
            @RequestParam(required = false) BigDecimal minAmount,
            @Parameter(description = "Maximum order amount")
            @RequestParam(required = false) BigDecimal maxAmount,
            @Parameter(description = "Start date for order creation")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "End date for order creation")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @Parameter(description = "Page number (0-indexed)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort by field", example = "createdAt")
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction", example = "DESC")
            @RequestParam(defaultValue = "DESC") String sortDirection) {

        if (page < 0) {
            throw new IllegalArgumentException("page must not be negative");
        }
        if (size < 1) {
            throw new IllegalArgumentException("size must be at least 1");
        }
        if (size > 100) {
            throw new IllegalArgumentException("size must not exceed 100");
        }
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sortBy field: '" + sortBy + "'. Allowed: " + ALLOWED_SORT_FIELDS);
        }
        if (minAmount != null && maxAmount != null && minAmount.compareTo(maxAmount) > 0) {
            throw new IllegalArgumentException("minAmount must not be greater than maxAmount");
        }
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must not be after endDate");
        }

        log.info("GET /api/v1/orders/search - Filtering orders with criteria");

        OrderFilter filter = OrderFilter.builder()
                .customerName(customerName)
                .status(status)
                .minAmount(minAmount)
                .maxAmount(maxAmount)
                .startDate(startDate)
                .endDate(endDate)
                .build();

        Sort.Direction direction = Sort.Direction.fromString(sortDirection);
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<OrderDTO> orders = orderService.filterOrders(filter, pageable);
        return ResponseEntity.ok(PageResponseDTO.fromPage(orders));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an order", description = "Updates an existing order with the provided details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order updated successfully",
                    content = @Content(schema = @Schema(implementation = OrderDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "404", description = "Order not found"),
            @ApiResponse(responseCode = "409", description = "Order number already exists")
    })
    public ResponseEntity<OrderDTO> updateOrder(
            @PathVariable Long id,
            @Valid @RequestBody OrderDTO orderDTO) {
        log.info("PUT /api/v1/orders/{} - Updating order", id);
        OrderDTO updatedOrder = orderService.updateOrder(id, orderDTO);
        return ResponseEntity.ok(updatedOrder);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update order status", description = "Updates the status of an order")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order status updated successfully",
                    content = @Content(schema = @Schema(implementation = OrderDTO.class))),
            @ApiResponse(responseCode = "404", description = "Order not found"),
            @ApiResponse(responseCode = "400", description = "Invalid status")
    })
    public ResponseEntity<OrderDTO> updateOrderStatus(
            @PathVariable Long id,
            @Parameter(description = "New order status (PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED, RETURNED)")
            @RequestParam String status) {
        log.info("PATCH /api/v1/orders/{}/status - Updating order status to: {}", id, status);
        OrderDTO updatedOrder = orderService.updateOrderStatus(id, status);
        return ResponseEntity.ok(updatedOrder);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an order", description = "Deletes an order by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Order deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        log.info("DELETE /api/v1/orders/{} - Deleting order", id);
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}
