package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.TestDriveDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.TestDriveCreateRequest;
import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import com.graduation.project.ecommerce.vinfastauto.entities.Product;
import com.graduation.project.ecommerce.vinfastauto.entities.TestDrive;
import com.graduation.project.ecommerce.vinfastauto.enums.KycStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.TestDriveStatus;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.TestDriveMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.CustomerRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.EmployeeRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.ProductRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.TestDriveRepository;
import com.graduation.project.ecommerce.vinfastauto.services.impl.TestDriveServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TestDriveServiceImplTest {

    @Mock private TestDriveRepository testDriveRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private ProductRepository productRepository;
    @Mock private TestDriveMapper testDriveMapper;
    @Mock private NotificationService notificationService;

    @InjectMocks private TestDriveServiceImpl testDriveService;

    private TestDriveCreateRequest validRequest() {
        TestDriveCreateRequest request = new TestDriveCreateRequest();
        request.setProductCode("PROD-1");
        request.setVariantCode("VAR-1");
        request.setScheduledDate(LocalDateTime.now().plusHours(2));
        request.setLocation("Ha Noi Showroom");
        request.setExpectedDurationMinutes(30);
        request.setNote("Prefer morning slot");
        return request;
    }

    private Customer customer(KycStatus kycStatus) {
        return Customer.builder()
                .customerCode("CUS-1")
                .fullName("Nguyen Van A")
                .phone("0900000000")
                .kycStatus(kycStatus)
                .build();
    }

    private Product product() {
        return Product.builder()
                .productCode("PROD-1")
                .name("VF 8")
                .build();
    }

    @ParameterizedTest
    @EnumSource(value = KycStatus.class, names = {"UNVERIFIED", "PENDING", "REJECTED"})
    @DisplayName("bookTestDrive_customerWithoutVerifiedKyc_throwsKycNotVerified")
    void bookTestDrive_customerWithoutVerifiedKyc_throwsKycNotVerified(KycStatus kycStatus) {
        TestDriveCreateRequest request = validRequest();
        when(customerRepository.findByCustomerCode("CUS-1")).thenReturn(Optional.of(customer(kycStatus)));

        assertThatThrownBy(() -> testDriveService.bookTestDrive("CUS-1", request))
                .isInstanceOf(AppException.class)
                .extracting(e -> ((AppException) e).getErrorCode())
                .isEqualTo(ErrorCode.KYC_NOT_VERIFIED);

        verify(testDriveRepository, never()).existsDuplicateBooking(anyString(), anyString(), any());
        verify(productRepository, never()).findByProductCode(anyString());
        verify(testDriveRepository, never()).save(any());
    }

    @Test
    @DisplayName("bookTestDrive_verifiedCustomer_savesPendingBooking")
    void bookTestDrive_verifiedCustomer_savesPendingBooking() {
        TestDriveCreateRequest request = validRequest();
        Customer customer = customer(KycStatus.VERIFIED);
        Product product = product();

        when(customerRepository.findByCustomerCode("CUS-1")).thenReturn(Optional.of(customer));
        when(testDriveRepository.existsDuplicateBooking(
                eq("CUS-1"),
                eq("PROD-1"),
                eq(request.getScheduledDate()))).thenReturn(false);
        when(productRepository.findByProductCode("PROD-1")).thenReturn(Optional.of(product));
        when(testDriveRepository.existsByTestDriveCode(anyString())).thenReturn(false);
        when(testDriveRepository.save(any(TestDrive.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(testDriveMapper.toDto(any(TestDrive.class))).thenReturn(
                TestDriveDto.builder().testDriveCode("TDR-1").status(TestDriveStatus.PENDING).build());

        TestDriveDto result = testDriveService.bookTestDrive("CUS-1", request);

        assertThat(result.getStatus()).isEqualTo(TestDriveStatus.PENDING);

        ArgumentCaptor<TestDrive> captor = ArgumentCaptor.forClass(TestDrive.class);
        verify(testDriveRepository).save(captor.capture());
        TestDrive saved = captor.getValue();
        assertThat(saved.getCustomer()).isEqualTo(customer);
        assertThat(saved.getProduct()).isEqualTo(product);
        assertThat(saved.getVariantCode()).isEqualTo("VAR-1");
        assertThat(saved.getStatus()).isEqualTo(TestDriveStatus.PENDING);
        assertThat(saved.getExpectedDurationMinutes()).isEqualTo(30);
    }
}
