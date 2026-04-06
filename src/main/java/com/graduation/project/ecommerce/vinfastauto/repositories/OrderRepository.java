package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.Order;
import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {

    Optional<Order> findByOrderCode(String orderCode);

    boolean existsByOrderCode(String orderCode);

    List<Order> findByCustomer_CustomerCode(String customerCode);

    List<Order> findByAssignedEmployee_EmployeeCode(String employeeCode);

    List<Order> findByStatus(OrderStatus status);

    List<Order> findByProductSku_Sku(String sku);
}
