package com.epam.orders.controller;

import com.epam.orders.dto.OrderDTO;
import com.epam.orders.entity.OrderStatus;
import com.epam.orders.filter.OrderFilter;
import com.epam.orders.service.OrderService;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    private static final String ORDERS_URL = "/api/v1/orders";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    // --- helpers ---

    private Page<OrderDTO> pageOf(int zeroIndexedPage, int size, List<OrderDTO> content, long total) {
        return new PageImpl<>(content, PageRequest.of(zeroIndexedPage, size), total);
    }

    private Page<OrderDTO> emptyPage(int zeroIndexedPage, int size) {
        return pageOf(zeroIndexedPage, size, Collections.emptyList(), 0);
    }

    private OrderDTO sampleDTO() {
        return OrderDTO.builder()
                .id(1L)
                .orderNumber("ORD-001")
                .customerName("Alice")
                .customerEmail("alice@example.com")
                .customerPhone("12345")
                .totalAmount(new BigDecimal("99.99"))
                .status(OrderStatus.PENDING)
                .build();
    }

    // =========================================================================
    // Default parameter tests
    // =========================================================================

    @Nested
    class Defaults {

        @Test
        void noParams_returnsOkWithDefaultMetadata() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.pageNumber").value(0))
                    .andExpect(jsonPath("$.pageSize").value(10))
                    .andExpect(jsonPath("$.offset").value(0))
                    .andExpect(jsonPath("$.totalElements").value(0))
                    .andExpect(jsonPath("$.totalPages").value(0))
                    .andExpect(jsonPath("$.firstPage").value(true))
                    .andExpect(jsonPath("$.lastPage").value(true))
                    .andExpect(jsonPath("$.hasNextPage").value(false))
                    .andExpect(jsonPath("$.hasPreviousPage").value(false));
        }

        @Test
        void noParams_allFiltersNull() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL)).andExpect(status().isOk());

            ArgumentCaptor<OrderFilter> filterCaptor = ArgumentCaptor.forClass(OrderFilter.class);
            verify(orderService).filterOrders(filterCaptor.capture(), any());

            OrderFilter filter = filterCaptor.getValue();
            assertThat(filter.getStatus()).isNull();
            assertThat(filter.getStartDate()).isNull();
            assertThat(filter.getEndDate()).isNull();
            assertThat(filter.getMinAmount()).isNull();
            assertThat(filter.getMaxAmount()).isNull();
        }

        @Test
        void noParams_defaultPageIsFirst1IndexedPage() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL)).andExpect(status().isOk());

            ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
            verify(orderService).filterOrders(any(), pageableCaptor.capture());

            Pageable pageable = pageableCaptor.getValue();
            assertThat(pageable.getPageNumber()).isEqualTo(0); // 1-indexed page=1 → index 0
            assertThat(pageable.getPageSize()).isEqualTo(10);
            assertThat(pageable.getOffset()).isEqualTo(0L);
        }

        @Test
        void noParams_defaultSortIsCreatedAtDesc() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL)).andExpect(status().isOk());

            ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
            verify(orderService).filterOrders(any(), pageableCaptor.capture());

            Sort sort = pageableCaptor.getValue().getSort();
            Sort.Order order = sort.getOrderFor("createdAt");
            assertThat(order).isNotNull();
            assertThat(order.getDirection()).isEqualTo(Sort.Direction.DESC);
        }
    }

    // =========================================================================
    // Pagination — custom parameters
    // =========================================================================

    @Nested
    class PaginationCustomParams {

        @Test
        void page1_limit10_offsetIs0() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL).param("page", "1").param("limit", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.offset").value(0));

            ArgumentCaptor<Pageable> cap = ArgumentCaptor.forClass(Pageable.class);
            verify(orderService).filterOrders(any(), cap.capture());
            assertThat(cap.getValue().getPageNumber()).isEqualTo(0);
            assertThat(cap.getValue().getOffset()).isEqualTo(0L);
        }

        @Test
        void page2_limit10_offsetIs10() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(1, 10));

            mockMvc.perform(get(ORDERS_URL).param("page", "2").param("limit", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.offset").value(10));

            ArgumentCaptor<Pageable> cap = ArgumentCaptor.forClass(Pageable.class);
            verify(orderService).filterOrders(any(), cap.capture());
            assertThat(cap.getValue().getPageNumber()).isEqualTo(1); // 1-indexed page=2 → index 1
            assertThat(cap.getValue().getOffset()).isEqualTo(10L);
        }

        @Test
        void page3_limit5_offsetIs10() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(2, 5));

            mockMvc.perform(get(ORDERS_URL).param("page", "3").param("limit", "5"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.offset").value(10));

            ArgumentCaptor<Pageable> cap = ArgumentCaptor.forClass(Pageable.class);
            verify(orderService).filterOrders(any(), cap.capture());
            assertThat(cap.getValue().getPageNumber()).isEqualTo(2);
            assertThat(cap.getValue().getOffset()).isEqualTo(10L);
        }

        @Test
        void limit1_isAccepted() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 1));

            mockMvc.perform(get(ORDERS_URL).param("limit", "1"))
                    .andExpect(status().isOk());

            ArgumentCaptor<Pageable> cap = ArgumentCaptor.forClass(Pageable.class);
            verify(orderService).filterOrders(any(), cap.capture());
            assertThat(cap.getValue().getPageSize()).isEqualTo(1);
        }

        @Test
        void limit100_isAccepted() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 100));

            mockMvc.perform(get(ORDERS_URL).param("limit", "100"))
                    .andExpect(status().isOk());
        }

        @Test
        void customSortByTotalAmountAsc() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL)
                            .param("sortBy", "totalAmount")
                            .param("sortDirection", "ASC"))
                    .andExpect(status().isOk());

            ArgumentCaptor<Pageable> cap = ArgumentCaptor.forClass(Pageable.class);
            verify(orderService).filterOrders(any(), cap.capture());

            Sort.Order sortOrder = cap.getValue().getSort().getOrderFor("totalAmount");
            assertThat(sortOrder).isNotNull();
            assertThat(sortOrder.getDirection()).isEqualTo(Sort.Direction.ASC);
        }
    }

    // =========================================================================
    // Pagination — response metadata
    // =========================================================================

    @Nested
    class ResponseMetadata {

        @Test
        void multiPageResult_metadataReflectsCorrectly() throws Exception {
            // 25 total items, page 1 of 3 (limit 10): 10 items on first page
            // offset(0) + pageSize(10) = 10 <= 25, so Spring does NOT recalculate total
            Page<OrderDTO> firstPage = pageOf(0, 10, Collections.nCopies(10, sampleDTO()), 25);
            when(orderService.filterOrders(any(), any())).thenReturn(firstPage);

            mockMvc.perform(get(ORDERS_URL).param("page", "1").param("limit", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.pageNumber").value(0))
                    .andExpect(jsonPath("$.pageSize").value(10))
                    .andExpect(jsonPath("$.offset").value(0))
                    .andExpect(jsonPath("$.totalElements").value(25))
                    .andExpect(jsonPath("$.totalPages").value(3))
                    .andExpect(jsonPath("$.firstPage").value(true))
                    .andExpect(jsonPath("$.lastPage").value(false))
                    .andExpect(jsonPath("$.hasNextPage").value(true))
                    .andExpect(jsonPath("$.hasPreviousPage").value(false));
        }

        @Test
        void lastPage_metadataReflectsCorrectly() throws Exception {
            // 25 total, page 3 of 3 (limit 10): 5 items on last page
            // Spring PageImpl recalculates total as offset(20) + content.size(5) = 25
            Page<OrderDTO> lastPage = pageOf(2, 10, Collections.nCopies(5, sampleDTO()), 25);
            when(orderService.filterOrders(any(), any())).thenReturn(lastPage);

            mockMvc.perform(get(ORDERS_URL).param("page", "3").param("limit", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.pageNumber").value(2))
                    .andExpect(jsonPath("$.pageSize").value(10))
                    .andExpect(jsonPath("$.offset").value(20))
                    .andExpect(jsonPath("$.totalElements").value(25))
                    .andExpect(jsonPath("$.totalPages").value(3))
                    .andExpect(jsonPath("$.firstPage").value(false))
                    .andExpect(jsonPath("$.lastPage").value(true))
                    .andExpect(jsonPath("$.hasNextPage").value(false))
                    .andExpect(jsonPath("$.hasPreviousPage").value(true));
        }

        @Test
        void contentIsReturnedInResponse() throws Exception {
            OrderDTO dto = sampleDTO();
            when(orderService.filterOrders(any(), any()))
                    .thenReturn(pageOf(0, 10, List.of(dto), 1));

            mockMvc.perform(get(ORDERS_URL))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content.length()").value(1))
                    .andExpect(jsonPath("$.content[0].orderNumber").value("ORD-001"))
                    .andExpect(jsonPath("$.content[0].customerName").value("Alice"))
                    .andExpect(jsonPath("$.content[0].status").value("PENDING"));
        }

        @Test
        void emptyResult_contentIsEmptyArray() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content.length()").value(0))
                    .andExpect(jsonPath("$.totalElements").value(0));
        }
    }

    // =========================================================================
    // Filters — individual parameters
    // =========================================================================

    @Nested
    class FilterParams {

        @ParameterizedTest
        @EnumSource(OrderStatus.class)
        void eachStatusValue_isForwardedCorrectly(OrderStatus status) throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL).param("status", status.name()))
                    .andExpect(status().isOk());

            ArgumentCaptor<OrderFilter> filterCaptor = ArgumentCaptor.forClass(OrderFilter.class);
            verify(orderService).filterOrders(filterCaptor.capture(), any());
            assertThat(filterCaptor.getValue().getStatus()).isEqualTo(status);
        }

        @Test
        void minAmountOnly_maxAmountRemainsNull() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL).param("minAmount", "50.00"))
                    .andExpect(status().isOk());

            ArgumentCaptor<OrderFilter> filterCaptor = ArgumentCaptor.forClass(OrderFilter.class);
            verify(orderService).filterOrders(filterCaptor.capture(), any());

            OrderFilter filter = filterCaptor.getValue();
            assertThat(filter.getMinAmount()).isEqualByComparingTo(new BigDecimal("50.00"));
            assertThat(filter.getMaxAmount()).isNull();
        }

        @Test
        void maxAmountOnly_minAmountRemainsNull() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL).param("maxAmount", "200.00"))
                    .andExpect(status().isOk());

            ArgumentCaptor<OrderFilter> filterCaptor = ArgumentCaptor.forClass(OrderFilter.class);
            verify(orderService).filterOrders(filterCaptor.capture(), any());

            OrderFilter filter = filterCaptor.getValue();
            assertThat(filter.getMinAmount()).isNull();
            assertThat(filter.getMaxAmount()).isEqualByComparingTo(new BigDecimal("200.00"));
        }

        @Test
        void minAndMaxAmount_bothForwarded() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL)
                            .param("minAmount", "10.00")
                            .param("maxAmount", "200.00"))
                    .andExpect(status().isOk());

            ArgumentCaptor<OrderFilter> filterCaptor = ArgumentCaptor.forClass(OrderFilter.class);
            verify(orderService).filterOrders(filterCaptor.capture(), any());

            OrderFilter filter = filterCaptor.getValue();
            assertThat(filter.getMinAmount()).isEqualByComparingTo(new BigDecimal("10.00"));
            assertThat(filter.getMaxAmount()).isEqualByComparingTo(new BigDecimal("200.00"));
        }

        @Test
        void startDateOnly_endDateRemainsNull() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL).param("startDate", "2025-01-01T00:00:00"))
                    .andExpect(status().isOk());

            ArgumentCaptor<OrderFilter> filterCaptor = ArgumentCaptor.forClass(OrderFilter.class);
            verify(orderService).filterOrders(filterCaptor.capture(), any());

            OrderFilter filter = filterCaptor.getValue();
            assertThat(filter.getStartDate()).isEqualTo(LocalDateTime.of(2025, 1, 1, 0, 0, 0));
            assertThat(filter.getEndDate()).isNull();
        }

        @Test
        void endDateOnly_startDateRemainsNull() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL).param("endDate", "2026-01-01T00:00:00"))
                    .andExpect(status().isOk());

            ArgumentCaptor<OrderFilter> filterCaptor = ArgumentCaptor.forClass(OrderFilter.class);
            verify(orderService).filterOrders(filterCaptor.capture(), any());

            OrderFilter filter = filterCaptor.getValue();
            assertThat(filter.getStartDate()).isNull();
            assertThat(filter.getEndDate()).isEqualTo(LocalDateTime.of(2026, 1, 1, 0, 0, 0));
        }

        @Test
        void dateRange_bothDatesForwarded() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL)
                            .param("startDate", "2025-01-01T00:00:00")
                            .param("endDate", "2026-01-01T00:00:00"))
                    .andExpect(status().isOk());

            ArgumentCaptor<OrderFilter> filterCaptor = ArgumentCaptor.forClass(OrderFilter.class);
            verify(orderService).filterOrders(filterCaptor.capture(), any());

            OrderFilter filter = filterCaptor.getValue();
            assertThat(filter.getStartDate()).isEqualTo(LocalDateTime.of(2025, 1, 1, 0, 0, 0));
            assertThat(filter.getEndDate()).isEqualTo(LocalDateTime.of(2026, 1, 1, 0, 0, 0));
        }

        @Test
        void allFiltersAndCustomPagination_allForwardedCorrectly() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(1, 5));

            mockMvc.perform(get(ORDERS_URL)
                            .param("page", "2")
                            .param("limit", "5")
                            .param("status", "DELIVERED")
                            .param("minAmount", "100.00")
                            .param("maxAmount", "500.00")
                            .param("startDate", "2025-06-01T00:00:00")
                            .param("endDate", "2025-12-31T23:59:59")
                            .param("sortBy", "totalAmount")
                            .param("sortDirection", "ASC"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.offset").value(5));

            ArgumentCaptor<OrderFilter> filterCaptor = ArgumentCaptor.forClass(OrderFilter.class);
            ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
            verify(orderService).filterOrders(filterCaptor.capture(), pageableCaptor.capture());

            OrderFilter filter = filterCaptor.getValue();
            assertThat(filter.getStatus()).isEqualTo(OrderStatus.DELIVERED);
            assertThat(filter.getMinAmount()).isEqualByComparingTo(new BigDecimal("100.00"));
            assertThat(filter.getMaxAmount()).isEqualByComparingTo(new BigDecimal("500.00"));
            assertThat(filter.getStartDate()).isEqualTo(LocalDateTime.of(2025, 6, 1, 0, 0, 0));
            assertThat(filter.getEndDate()).isEqualTo(LocalDateTime.of(2025, 12, 31, 23, 59, 59));

            Pageable pageable = pageableCaptor.getValue();
            assertThat(pageable.getPageNumber()).isEqualTo(1);
            assertThat(pageable.getPageSize()).isEqualTo(5);
            assertThat(pageable.getOffset()).isEqualTo(5L);
            assertThat(pageable.getSort().getOrderFor("totalAmount").getDirection())
                    .isEqualTo(Sort.Direction.ASC);
        }
    }

    // =========================================================================
    // Invalid inputs — pagination bounds
    // =========================================================================

    @Nested
    class InvalidPaginationInputs {

        @Test
        void page0_returnsBadRequest() throws Exception {
            mockMvc.perform(get(ORDERS_URL).param("page", "0"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                    .andExpect(jsonPath("$.message").value("page must be at least 1"));
        }

        @Test
        void pageNegative_returnsBadRequest() throws Exception {
            mockMvc.perform(get(ORDERS_URL).param("page", "-5"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                    .andExpect(jsonPath("$.message").value("page must be at least 1"));
        }

        @Test
        void limit0_returnsBadRequest() throws Exception {
            mockMvc.perform(get(ORDERS_URL).param("limit", "0"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                    .andExpect(jsonPath("$.message").value("limit must be at least 1"));
        }

        @Test
        void limitNegative_returnsBadRequest() throws Exception {
            mockMvc.perform(get(ORDERS_URL).param("limit", "-1"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                    .andExpect(jsonPath("$.message").value("limit must be at least 1"));
        }

        @Test
        void limit101_returnsBadRequest() throws Exception {
            mockMvc.perform(get(ORDERS_URL).param("limit", "101"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                    .andExpect(jsonPath("$.message").value("limit must not exceed 100"));
        }

        @ParameterizedTest
        @ValueSource(strings = {"999", "1000", "10000"})
        void limitFarAboveMax_returnsBadRequest(String limit) throws Exception {
            mockMvc.perform(get(ORDERS_URL).param("limit", limit))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
        }

        @Test
        void pageNotANumber_returnsBadRequest() throws Exception {
            mockMvc.perform(get(ORDERS_URL).param("page", "abc"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void limitNotANumber_returnsBadRequest() throws Exception {
            mockMvc.perform(get(ORDERS_URL).param("limit", "ten"))
                    .andExpect(status().isBadRequest());
        }
    }

    // =========================================================================
    // Invalid inputs — filter values
    // =========================================================================

    @Nested
    class InvalidFilterInputs {

        @Test
        void invalidStatus_returnsBadRequest() throws Exception {
            mockMvc.perform(get(ORDERS_URL).param("status", "INVALID_STATUS"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
        }

        @Test
        void invalidDateFormat_returnsBadRequest() throws Exception {
            mockMvc.perform(get(ORDERS_URL).param("startDate", "not-a-date"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void invalidEndDateFormat_returnsBadRequest() throws Exception {
            mockMvc.perform(get(ORDERS_URL).param("endDate", "31-01-2025"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void invalidMinAmount_returnsBadRequest() throws Exception {
            mockMvc.perform(get(ORDERS_URL).param("minAmount", "notanumber"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void invalidSortDirection_returnsBadRequest() throws Exception {
            mockMvc.perform(get(ORDERS_URL).param("sortDirection", "SIDEWAYS"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
        }

        @Test
        void invalidSortByField_returnsBadRequest() throws Exception {
            mockMvc.perform(get(ORDERS_URL).param("sortBy", "nonExistentField"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                    .andExpect(jsonPath("$.message").value(containsString("Invalid sortBy field")));
        }

        @Test
        void sqlInjectionAttemptInSortBy_returnsBadRequest() throws Exception {
            mockMvc.perform(get(ORDERS_URL).param("sortBy", "id; DROP TABLE orders--"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "id", "orderNumber", "customerName", "customerEmail",
                "totalAmount", "status", "createdAt", "updatedAt", "completedAt"
        })
        void validSortByFields_areAccepted(String sortBy) throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL).param("sortBy", sortBy))
                    .andExpect(status().isOk());
        }
    }

    // =========================================================================
    // Invalid inputs — range validation
    // =========================================================================

    @Nested
    class InvalidRangeInputs {

        @Test
        void minAmountGreaterThanMaxAmount_returnsBadRequest() throws Exception {
            mockMvc.perform(get(ORDERS_URL)
                            .param("minAmount", "500.00")
                            .param("maxAmount", "10.00"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                    .andExpect(jsonPath("$.message").value("minAmount must not be greater than maxAmount"));
        }

        @Test
        void minAmountEqualsMaxAmount_isAccepted() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL)
                            .param("minAmount", "100.00")
                            .param("maxAmount", "100.00"))
                    .andExpect(status().isOk());
        }

        @Test
        void startDateAfterEndDate_returnsBadRequest() throws Exception {
            mockMvc.perform(get(ORDERS_URL)
                            .param("startDate", "2026-01-01T00:00:00")
                            .param("endDate", "2025-01-01T00:00:00"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                    .andExpect(jsonPath("$.message").value("startDate must not be after endDate"));
        }

        @Test
        void startDateEqualsEndDate_isAccepted() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL)
                            .param("startDate", "2025-06-15T12:00:00")
                            .param("endDate", "2025-06-15T12:00:00"))
                    .andExpect(status().isOk());
        }

        @Test
        void onlyMinAmountProvided_noRangeValidationError() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL).param("minAmount", "999.00"))
                    .andExpect(status().isOk());
        }

        @Test
        void onlyStartDateProvided_noRangeValidationError() throws Exception {
            when(orderService.filterOrders(any(), any())).thenReturn(emptyPage(0, 10));

            mockMvc.perform(get(ORDERS_URL).param("startDate", "2025-01-01T00:00:00"))
                    .andExpect(status().isOk());
        }
    }
}
