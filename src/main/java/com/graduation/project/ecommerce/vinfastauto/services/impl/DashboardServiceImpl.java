package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.graduation.project.ecommerce.vinfastauto.dtos.DashboardStatsDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.OrderDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.TestDriveDto;
import com.graduation.project.ecommerce.vinfastauto.enums.Status;
import com.graduation.project.ecommerce.vinfastauto.enums.TestDriveStatus;
import com.graduation.project.ecommerce.vinfastauto.mappers.OrderMapper;
import com.graduation.project.ecommerce.vinfastauto.mappers.TestDriveMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.CustomerRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.EmployeeRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.OrderRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.ProductRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.TestDriveRepository;
import com.graduation.project.ecommerce.vinfastauto.services.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final TestDriveRepository testDriveRepository;
    private final EmployeeRepository employeeRepository;
    private final OrderMapper orderMapper;
    private final TestDriveMapper testDriveMapper;

    @Override
    public DashboardStatsDto getStats() {
        long totalCustomers = customerRepository.count();
        long totalProducts = productRepository.count();
        long totalOrders = orderRepository.count();
        long totalTestDrives = testDriveRepository.count();
        long pendingTestDrives = testDriveRepository.findByStatus(TestDriveStatus.PENDING).size();
        long activeEmployees = employeeRepository.findByStatus(Status.ACTIVE).size();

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
                .recentOrders(recentOrders)
                .recentTestDrives(recentTestDrives)
                .build();
    }
}
