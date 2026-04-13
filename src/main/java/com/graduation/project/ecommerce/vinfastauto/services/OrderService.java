package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.OrderDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OrderCancelRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OrderCreateRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;
import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;

public interface OrderService {

    // Customer-facing
    PagedResponse<OrderDto> getMyOrders(String customerCode, int page, int size);
    OrderDto getMyOrderDetail(String customerCode, String orderCode);
    OrderDto createOrder(String customerCode, OrderCreateRequest request);
    OrderDto cancelMyOrder(String customerCode, String orderCode, OrderCancelRequest request);

    // Internal (staff)
    PagedResponse<OrderDto> getAllOrders(int page, int size, OrderStatus status);
    OrderDto getOrderDetail(String orderCode);
    OrderDto updateOrderStatus(String orderCode, OrderStatus newStatus, String employeeCode);
    OrderDto assignEmployee(String orderCode, String employeeCode);
}
