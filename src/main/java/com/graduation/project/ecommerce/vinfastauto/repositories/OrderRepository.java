package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.Order;
import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {

    @EntityGraph(attributePaths = {
        "statusHistory",
        "customer",
        "assignedEmployee",
        "productSku",
        "productSku.variant",
        "productSku.variant.product"
    })
    Optional<Order> findByOrderCode(String orderCode);

    boolean existsByOrderCode(String orderCode);

    @EntityGraph(attributePaths = {
        "customer",
        "assignedEmployee",
        "productSku",
        "productSku.variant",
        "productSku.variant.product"
    })
    Page<Order> findByCustomer_CustomerCode(String customerCode, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {
        "customer",
        "assignedEmployee",
        "productSku",
        "productSku.variant",
        "productSku.variant.product"
    })
    Page<Order> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {
        "customer",
        "assignedEmployee",
        "productSku",
        "productSku.variant",
        "productSku.variant.product"
    })
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    long countByStatus(OrderStatus status);

    List<Order> findByAssignedEmployee_EmployeeCode(String employeeCode);

    List<Order> findByProductSku_Sku(String sku);

    @EntityGraph(attributePaths = {
        "customer",
        "productSku",
        "productSku.variant",
        "productSku.variant.product"
    })
    List<Order> findByStatusAndHandoverDateBetween(
        OrderStatus status,
        LocalDateTime from,
        LocalDateTime to);

    @EntityGraph(attributePaths = {
        "customer",
        "productSku",
        "productSku.variant",
        "productSku.variant.product"
    })
    List<Order> findByStatusInAndTestDriveDateBetween(
        List<OrderStatus> statuses,
        LocalDateTime from,
        LocalDateTime to);

    @EntityGraph(attributePaths = {
        "customer",
        "assignedEmployee",
        "productSku",
        "productSku.variant",
        "productSku.variant.product"
    })
    @Query("SELECT o FROM Order o WHERE o.assignedEmployee.employeeCode = :employeeCode OR o.assignedEmployee IS NULL")
    Page<Order> findVisibleToEmployee(@Param("employeeCode") String employeeCode, Pageable pageable);

    @EntityGraph(attributePaths = {
        "customer",
        "assignedEmployee",
        "productSku",
        "productSku.variant",
        "productSku.variant.product"
    })
    @Query("SELECT o FROM Order o WHERE (o.assignedEmployee.employeeCode = :employeeCode OR o.assignedEmployee IS NULL) AND o.status = :status")
    Page<Order> findByStatusVisibleToEmployee(@Param("employeeCode") String employeeCode, @Param("status") OrderStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {
        "customer",
        "assignedEmployee",
        "productSku",
        "productSku.variant",
        "productSku.variant.product"
    })
    @Query("SELECT o FROM Order o WHERE " +
        "(:orderCode IS NULL OR LOWER(o.orderCode) LIKE LOWER(CONCAT('%', :orderCode, '%'))) AND " +
        "(:customerQuery IS NULL OR LOWER(o.customer.customerCode) LIKE LOWER(CONCAT('%', :customerQuery, '%')) " +
        "OR LOWER(o.customer.fullName) LIKE LOWER(CONCAT('%', :customerQuery, '%')) " +
        "OR LOWER(o.customer.phone) LIKE LOWER(CONCAT('%', :customerQuery, '%'))) AND " +
        "(:status IS NULL OR o.status = :status) AND " +
        "(:fromDate IS NULL OR o.createdAt >= :fromDate) AND " +
        "(:toDate IS NULL OR o.createdAt <= :toDate) AND " +
        "(:assignedEmployeeCode IS NULL " +
        "OR (:assignedEmployeeCode = 'UNASSIGNED' AND o.assignedEmployee IS NULL) " +
        "OR o.assignedEmployee.employeeCode = :assignedEmployeeCode) AND " +
        "(:skuKeyword IS NULL OR LOWER(o.productSku.sku) LIKE LOWER(CONCAT('%', :skuKeyword, '%')) " +
        "OR LOWER(COALESCE(o.productSku.variant.product.productCode, '')) LIKE LOWER(CONCAT('%', :skuKeyword, '%')) " +
        "OR LOWER(COALESCE(o.productSku.variant.product.name, '')) LIKE LOWER(CONCAT('%', :skuKeyword, '%')) " +
        "OR LOWER(COALESCE(o.productSku.variant.variantName, '')) LIKE LOWER(CONCAT('%', :skuKeyword, '%')) " +
        "OR LOWER(COALESCE(o.productSku.color.colorName, '')) LIKE LOWER(CONCAT('%', :skuKeyword, '%')))")
    Page<Order> searchOrdersForManager(
        @Param("orderCode") String orderCode,
        @Param("customerQuery") String customerQuery,
        @Param("status") OrderStatus status,
        @Param("fromDate") LocalDateTime fromDate,
        @Param("toDate") LocalDateTime toDate,
        @Param("assignedEmployeeCode") String assignedEmployeeCode,
        @Param("skuKeyword") String skuKeyword,
        Pageable pageable);

    @EntityGraph(attributePaths = {
        "customer",
        "assignedEmployee",
        "productSku",
        "productSku.variant",
        "productSku.variant.product"
    })
    @Query("SELECT o FROM Order o WHERE " +
        "(o.assignedEmployee.employeeCode = :employeeCode OR o.assignedEmployee IS NULL) AND " +
        "(:orderCode IS NULL OR LOWER(o.orderCode) LIKE LOWER(CONCAT('%', :orderCode, '%'))) AND " +
        "(:customerQuery IS NULL OR LOWER(o.customer.customerCode) LIKE LOWER(CONCAT('%', :customerQuery, '%')) " +
        "OR LOWER(o.customer.fullName) LIKE LOWER(CONCAT('%', :customerQuery, '%')) " +
        "OR LOWER(o.customer.phone) LIKE LOWER(CONCAT('%', :customerQuery, '%'))) AND " +
        "(:status IS NULL OR o.status = :status) AND " +
        "(:fromDate IS NULL OR o.createdAt >= :fromDate) AND " +
        "(:toDate IS NULL OR o.createdAt <= :toDate) AND " +
        "(:assignedEmployeeCode IS NULL " +
        "OR (:assignedEmployeeCode = 'UNASSIGNED' AND o.assignedEmployee IS NULL) " +
        "OR o.assignedEmployee.employeeCode = :assignedEmployeeCode) AND " +
        "(:skuKeyword IS NULL OR LOWER(o.productSku.sku) LIKE LOWER(CONCAT('%', :skuKeyword, '%')) " +
        "OR LOWER(COALESCE(o.productSku.variant.product.productCode, '')) LIKE LOWER(CONCAT('%', :skuKeyword, '%')) " +
        "OR LOWER(COALESCE(o.productSku.variant.product.name, '')) LIKE LOWER(CONCAT('%', :skuKeyword, '%')) " +
        "OR LOWER(COALESCE(o.productSku.variant.variantName, '')) LIKE LOWER(CONCAT('%', :skuKeyword, '%')) " +
        "OR LOWER(COALESCE(o.productSku.color.colorName, '')) LIKE LOWER(CONCAT('%', :skuKeyword, '%')))")
    Page<Order> searchOrdersForEmployee(
        @Param("employeeCode") String employeeCode,
        @Param("orderCode") String orderCode,
        @Param("customerQuery") String customerQuery,
        @Param("status") OrderStatus status,
        @Param("fromDate") LocalDateTime fromDate,
        @Param("toDate") LocalDateTime toDate,
        @Param("assignedEmployeeCode") String assignedEmployeeCode,
        @Param("skuKeyword") String skuKeyword,
        Pageable pageable);

    @Query("SELECT o.status, COUNT(o), COALESCE(SUM(o.totalPrice), 0) FROM Order o GROUP BY o.status")
    List<Object[]> countAndRevenueByStatus();

    @Query(nativeQuery = true, value =
        "SELECT YEAR(created_at), MONTH(created_at), COALESCE(SUM(total_price), 0), COUNT(*) " +
        "FROM orders WHERE status = 'DELIVERED' " +
        "GROUP BY YEAR(created_at), MONTH(created_at) " +
        "ORDER BY 1 DESC, 2 DESC LIMIT 12")
    List<Object[]> monthlyRevenue();

    @Query("SELECT ps.variant.product.productCode, ps.variant.product.name, COUNT(o), COALESCE(SUM(o.totalPrice), 0) " +
        "FROM Order o JOIN o.productSku ps " +
        "GROUP BY ps.variant.product.productCode, ps.variant.product.name " +
        "ORDER BY COUNT(o) DESC")
    List<Object[]> orderStatsByProduct();

    @Query("SELECT o.assignedEmployee.employeeCode, o.assignedEmployee.fullName, COUNT(o), COALESCE(SUM(o.totalPrice), 0) " +
        "FROM Order o WHERE o.assignedEmployee IS NOT NULL " +
        "GROUP BY o.assignedEmployee.employeeCode, o.assignedEmployee.fullName " +
        "ORDER BY COUNT(o) DESC")
    List<Object[]> orderStatsByEmployee();
}
