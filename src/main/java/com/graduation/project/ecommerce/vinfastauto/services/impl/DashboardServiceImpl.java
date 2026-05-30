package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.graduation.project.ecommerce.vinfastauto.dtos.DashboardStatsDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.OrderDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.TestDriveDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.stats.EmployeeOrderStatDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.stats.EmployeeStatsDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.stats.EmployeeTestDriveStatDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.stats.MonthlyRevenueStatDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.stats.OrderStatusStatDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.stats.ProductOrderStatDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.stats.ProductStatsDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.stats.ProductTestDriveStatDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.stats.RevenueStatsDto;
import com.graduation.project.ecommerce.vinfastauto.enums.KycStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.MaintenanceStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.OrderStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.Status;
import com.graduation.project.ecommerce.vinfastauto.enums.TestDriveStatus;
import com.graduation.project.ecommerce.vinfastauto.mappers.OrderMapper;
import com.graduation.project.ecommerce.vinfastauto.mappers.TestDriveMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.CustomerRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.EmployeeRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.MaintenanceBookingRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.OrderRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.ProductRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.ProductSkuRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.TestDriveRepository;
import com.graduation.project.ecommerce.vinfastauto.services.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private static final int LOW_STOCK_THRESHOLD = 2;
    private static final List<TestDriveStatus> UPCOMING_TEST_DRIVE_STATUSES = List.of(
            TestDriveStatus.PENDING,
            TestDriveStatus.CONFIRMED
    );
    private static final List<MaintenanceStatus> UPCOMING_MAINTENANCE_STATUSES = List.of(
            MaintenanceStatus.PENDING,
            MaintenanceStatus.CONFIRMED,
            MaintenanceStatus.IN_PROGRESS
    );

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final TestDriveRepository testDriveRepository;
    private final EmployeeRepository employeeRepository;
    private final MaintenanceBookingRepository maintenanceBookingRepository;
    private final ProductSkuRepository productSkuRepository;
    private final OrderMapper orderMapper;
    private final TestDriveMapper testDriveMapper;

    @Override
    @Transactional(readOnly = true)
    public DashboardStatsDto getStats() {
        long totalCustomers = customerRepository.count();
        long totalProducts = productRepository.count();
        long totalOrders = orderRepository.count();
        long totalTestDrives = testDriveRepository.count();
        long pendingTestDrives = testDriveRepository.countByStatus(TestDriveStatus.PENDING);
        long activeEmployees = employeeRepository.countByStatus(Status.ACTIVE);
        long pendingDepositOrders = orderRepository.countByStatus(OrderStatus.PENDING_DEPOSIT);
        long pendingSalesConfirmationOrders = orderRepository.countByStatus(OrderStatus.DEPOSIT_PAID);
        long refundPendingOrders = orderRepository.countByStatus(OrderStatus.REFUND_PENDING);
        long pendingKycReviews = customerRepository.countByKycStatus(KycStatus.PENDING);
        long lowStockSkuCount = productSkuRepository.countByStockQuantityGreaterThanAndStockQuantityLessThanEqual(
                0,
                LOW_STOCK_THRESHOLD
        );
        long outOfStockSkuCount = productSkuRepository.countByStockQuantity(0);

        LocalDate today = LocalDate.now();
        LocalDateTime startOfToday = today.atStartOfDay();
        LocalDateTime endOfToday = startOfToday.plusDays(1).minusNanos(1);
        LocalDateTime startOfTomorrow = startOfToday.plusDays(1);
        LocalDateTime endOfTomorrow = startOfTomorrow.plusDays(1).minusNanos(1);

        long todayTestDrives = testDriveRepository.countByStatusInAndScheduledDateBetween(
                UPCOMING_TEST_DRIVE_STATUSES,
                startOfToday,
                endOfToday
        );
        long tomorrowTestDrives = testDriveRepository.countByStatusInAndScheduledDateBetween(
                UPCOMING_TEST_DRIVE_STATUSES,
                startOfTomorrow,
                endOfTomorrow
        );
        long upcomingMaintenanceBookings = maintenanceBookingRepository.countByStatusInAndScheduledDateBetween(
                UPCOMING_MAINTENANCE_STATUSES,
                startOfToday,
                endOfTomorrow
        );

        List<OrderDto> recentOrders = orderRepository
                .findAll(PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdAt")))
                .stream()
                .map(orderMapper::toDto)
                .toList();

        List<TestDriveDto> recentTestDrives = testDriveRepository
                .findAll(PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdAt")))
                .stream()
                .map(testDriveMapper::toDto)
                .toList();

        return DashboardStatsDto.builder()
                .totalCustomers(totalCustomers)
                .totalProducts(totalProducts)
                .totalOrders(totalOrders)
                .totalTestDrives(totalTestDrives)
                .pendingTestDrives(pendingTestDrives)
                .activeEmployees(activeEmployees)
                .pendingDepositOrders(pendingDepositOrders)
                .pendingSalesConfirmationOrders(pendingSalesConfirmationOrders)
                .refundPendingOrders(refundPendingOrders)
                .pendingKycReviews(pendingKycReviews)
                .todayTestDrives(todayTestDrives)
                .tomorrowTestDrives(tomorrowTestDrives)
                .upcomingMaintenanceBookings(upcomingMaintenanceBookings)
                .lowStockSkuCount(lowStockSkuCount)
                .outOfStockSkuCount(outOfStockSkuCount)
                .recentOrders(recentOrders)
                .recentTestDrives(recentTestDrives)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public RevenueStatsDto getRevenueStats() {
        List<Object[]> statusRows = orderRepository.countAndRevenueByStatus();
        List<OrderStatusStatDto> ordersByStatus = statusRows.stream()
                .map(row -> OrderStatusStatDto.builder()
                        .status(((OrderStatus) row[0]).name())
                        .count(((Number) row[1]).longValue())
                        .totalRevenue((BigDecimal) row[2])
                        .build())
                .toList();

        BigDecimal totalRevenue = ordersByStatus.stream()
                .filter(s -> s.getStatus().equals(OrderStatus.DELIVERED.name()))
                .map(OrderStatusStatDto::getTotalRevenue)
                .findFirst()
                .orElse(BigDecimal.ZERO);

        long totalDeliveredOrders = ordersByStatus.stream()
                .filter(s -> s.getStatus().equals(OrderStatus.DELIVERED.name()))
                .map(OrderStatusStatDto::getCount)
                .findFirst()
                .orElse(0L);

        List<Object[]> monthlyRows = orderRepository.monthlyRevenue();
        List<MonthlyRevenueStatDto> monthlyRevenue = monthlyRows.stream()
                .map(row -> MonthlyRevenueStatDto.builder()
                        .year(((Number) row[0]).intValue())
                        .month(((Number) row[1]).intValue())
                        .revenue((BigDecimal) row[2])
                        .orderCount(((Number) row[3]).longValue())
                        .build())
                .toList();

        return RevenueStatsDto.builder()
                .totalRevenue(totalRevenue)
                .totalDeliveredOrders(totalDeliveredOrders)
                .ordersByStatus(ordersByStatus)
                .monthlyRevenue(monthlyRevenue)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductStatsDto getProductStats() {
        List<Object[]> orderRows = orderRepository.orderStatsByProduct();
        List<ProductOrderStatDto> productOrders = orderRows.stream()
                .map(row -> ProductOrderStatDto.builder()
                        .productCode((String) row[0])
                        .productName((String) row[1])
                        .orderCount(((Number) row[2]).longValue())
                        .totalRevenue((BigDecimal) row[3])
                        .build())
                .toList();

        List<Object[]> testDriveRows = testDriveRepository.testDriveCountByProduct();
        List<ProductTestDriveStatDto> productTestDrives = testDriveRows.stream()
                .map(row -> ProductTestDriveStatDto.builder()
                        .productCode((String) row[0])
                        .productName((String) row[1])
                        .testDriveCount(((Number) row[2]).longValue())
                        .build())
                .toList();

        return ProductStatsDto.builder()
                .productOrders(productOrders)
                .productTestDrives(productTestDrives)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeStatsDto getEmployeeStats() {
        List<Object[]> orderRows = orderRepository.orderStatsByEmployee();
        List<EmployeeOrderStatDto> employeeOrders = orderRows.stream()
                .map(row -> EmployeeOrderStatDto.builder()
                        .employeeCode((String) row[0])
                        .employeeName((String) row[1])
                        .orderCount(((Number) row[2]).longValue())
                        .totalRevenue((BigDecimal) row[3])
                        .build())
                .toList();

        List<Object[]> testDriveRows = testDriveRepository.testDriveCountByEmployee();
        List<EmployeeTestDriveStatDto> employeeTestDrives = testDriveRows.stream()
                .map(row -> EmployeeTestDriveStatDto.builder()
                        .employeeCode((String) row[0])
                        .employeeName((String) row[1])
                        .testDriveCount(((Number) row[2]).longValue())
                        .build())
                .toList();

        return EmployeeStatsDto.builder()
                .employeeOrders(employeeOrders)
                .employeeTestDrives(employeeTestDrives)
                .build();
    }
}
