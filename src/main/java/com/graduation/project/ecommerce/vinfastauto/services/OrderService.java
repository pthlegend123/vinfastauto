package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.OrderDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.InternalOrderCreateRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.HandoverRescheduleRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.InternalHandoverRescheduleDecisionRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OrderCancelRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OrderCreateRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;

import java.io.UnsupportedEncodingException;
import java.time.LocalDate;
import java.time.LocalDateTime;

public interface OrderService {

    // Customer-facing
    PagedResponse<OrderDto> getMyOrders(String customerCode, int page, int size);
    OrderDto getMyOrderDetail(String customerCode, String orderCode);
    String createOrder(String customerCode, OrderCreateRequest request, String clientIp) throws UnsupportedEncodingException;
    String createDepositPaymentUrl(String customerCode, String orderCode, String clientIp) throws UnsupportedEncodingException;
    OrderDto cancelMyOrder(String customerCode, String orderCode, OrderCancelRequest request);
    OrderDto requestHandoverReschedule(String customerCode, String orderCode, HandoverRescheduleRequest request);

    // Internal (staff)
    PagedResponse<OrderDto> getAllOrders(
            int page,
            int size,
            OrderStatus status,
            String orderCode,
            String customerQuery,
            String assignedEmployeeCode,
            String skuKeyword,
            LocalDate fromDate,
            LocalDate toDate,
            String employeeCode,
            boolean isManager);
    OrderDto getOrderDetail(String orderCode, String employeeCode, boolean isManager);
    OrderDto createShowroomOrder(String employeeCode, InternalOrderCreateRequest request);
    OrderDto updateOrderStatus(String orderCode, OrderStatus newStatus, LocalDateTime handoverDate, String handoverLocation, String reason, String employeeCode);
    OrderDto reviewHandoverReschedule(
            String orderCode,
            InternalHandoverRescheduleDecisionRequest request,
            String employeeCode,
            boolean isManager);
    OrderDto assignEmployee(String orderCode, String employeeCode);
}
