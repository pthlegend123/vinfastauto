package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.OrderDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OrderCancelRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OrderCreateRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;

import java.io.UnsupportedEncodingException;
import java.time.LocalDate;

public interface OrderService {

    // Customer-facing
    PagedResponse<OrderDto> getMyOrders(String customerCode, int page, int size);
    OrderDto getMyOrderDetail(String customerCode, String orderCode);
    String createOrder(String customerCode, OrderCreateRequest request, String clientIp) throws UnsupportedEncodingException;
    OrderDto cancelMyOrder(String customerCode, String orderCode, OrderCancelRequest request);

    // Internal (staff)
    PagedResponse<OrderDto> getAllOrders(int page, int size, OrderStatus status, String orderCode, String customerCode, LocalDate fromDate, LocalDate toDate, String employeeCode, boolean isManager);
    OrderDto getOrderDetail(String orderCode, String employeeCode, boolean isManager);
    OrderDto updateOrderStatus(String orderCode, OrderStatus newStatus, String employeeCode);
    OrderDto assignEmployee(String orderCode, String employeeCode);
}
