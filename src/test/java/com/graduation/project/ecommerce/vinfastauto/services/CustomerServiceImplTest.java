package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.configs.security.JwtService;
import com.graduation.project.ecommerce.vinfastauto.dtos.CustomerDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.CustomerRegisterRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.KycReviewRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.KycUploadRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.LoginRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.UpdateProfileRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.LoginResponse;
import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import com.graduation.project.ecommerce.vinfastauto.enums.KycStatus;
import com.graduation.project.ecommerce.vinfastauto.enums.Status;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.CustomerMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.CustomerRepository;
import com.graduation.project.ecommerce.vinfastauto.services.impl.CustomerServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock private CustomerRepository customerRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private CustomerMapper customerMapper;
    @Mock private JwtService jwtService;

    @InjectMocks private CustomerServiceImpl customerService;

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private Customer activeCustomer() {
        return Customer.builder()
                .customerCode("CUS-ABCD1234")
                .username("alice")
                .passwordHash("hashed")
                .fullName("Alice")
                .phone("0901234567")
                .email("alice@example.com")
                .status(Status.ACTIVE)
                .kycStatus(KycStatus.UNVERIFIED)
                .build();
    }

    private CustomerDto dto(Customer c) {
        CustomerDto d = new CustomerDto();
        d.setCustomerCode(c.getCustomerCode());
        d.setUsername(c.getUsername());
        return d;
    }

    // ─── register() ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("register")
    class Register {

        private CustomerRegisterRequest request() {
            CustomerRegisterRequest r = new CustomerRegisterRequest();
            r.setUsername("alice");
            r.setPassword("secret");
            r.setFullName("Alice");
            r.setPhone("0901234567");
            r.setEmail("alice@example.com");
            return r;
        }

        @Test
        @DisplayName("register_uniqueUser_createsAndReturnsDto")
        void register_uniqueUser_createsAndReturnsDto() {
            when(customerRepository.existsByUsername("alice")).thenReturn(false);
            when(customerRepository.existsByPhone("0901234567")).thenReturn(false);
            when(customerRepository.existsByEmail("alice@example.com")).thenReturn(false);
            when(customerRepository.existsByCustomerCode(anyString())).thenReturn(false);
            when(passwordEncoder.encode("secret")).thenReturn("hashed");
            Customer saved = activeCustomer();
            when(customerRepository.save(any())).thenReturn(saved);
            CustomerDto expected = dto(saved);
            when(customerMapper.toDto(saved)).thenReturn(expected);

            CustomerDto result = customerService.register(request());

            assertThat(result.getCustomerCode()).isEqualTo("CUS-ABCD1234");
            ArgumentCaptor<Customer> cap = ArgumentCaptor.forClass(Customer.class);
            verify(customerRepository).save(cap.capture());
            assertThat(cap.getValue().getPasswordHash()).isEqualTo("hashed");
            assertThat(cap.getValue().getCustomerCode()).startsWith("CUS-");
        }

        @Test
        @DisplayName("register_duplicateUsername_throwsUsernameAlreadyExists")
        void register_duplicateUsername_throwsUsernameAlreadyExists() {
            when(customerRepository.existsByUsername("alice")).thenReturn(true);

            assertThatThrownBy(() -> customerService.register(request()))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.USERNAME_ALREADY_EXISTS);

            verify(customerRepository, never()).save(any());
        }

        @Test
        @DisplayName("register_duplicatePhone_throwsPhoneAlreadyExists")
        void register_duplicatePhone_throwsPhoneAlreadyExists() {
            when(customerRepository.existsByUsername("alice")).thenReturn(false);
            when(customerRepository.existsByPhone("0901234567")).thenReturn(true);

            assertThatThrownBy(() -> customerService.register(request()))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.PHONE_ALREADY_EXISTS);

            verify(customerRepository, never()).save(any());
        }

        @Test
        @DisplayName("register_duplicateEmail_throwsEmailAlreadyExists")
        void register_duplicateEmail_throwsEmailAlreadyExists() {
            when(customerRepository.existsByUsername("alice")).thenReturn(false);
            when(customerRepository.existsByPhone("0901234567")).thenReturn(false);
            when(customerRepository.existsByEmail("alice@example.com")).thenReturn(true);

            assertThatThrownBy(() -> customerService.register(request()))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.EMAIL_ALREADY_EXISTS);

            verify(customerRepository, never()).save(any());
        }

        @Test
        @DisplayName("register_noEmail_skipsEmailCheck")
        void register_noEmail_skipsEmailCheck() {
            CustomerRegisterRequest r = request();
            r.setEmail(null);
            when(customerRepository.existsByUsername("alice")).thenReturn(false);
            when(customerRepository.existsByPhone("0901234567")).thenReturn(false);
            when(customerRepository.existsByCustomerCode(anyString())).thenReturn(false);
            when(passwordEncoder.encode("secret")).thenReturn("hashed");
            Customer saved = activeCustomer();
            when(customerRepository.save(any())).thenReturn(saved);
            when(customerMapper.toDto(saved)).thenReturn(dto(saved));

            customerService.register(r);

            verify(customerRepository, never()).existsByEmail(anyString());
        }
    }

    // ─── login() ─────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("login")
    class Login {

        private LoginRequest request() {
            LoginRequest r = new LoginRequest();
            r.setUsername("alice");
            r.setPassword("secret");
            return r;
        }

        @Test
        @DisplayName("login_validCredentials_returnsToken")
        void login_validCredentials_returnsToken() {
            Customer customer = activeCustomer();
            when(customerRepository.findByUsername("alice")).thenReturn(Optional.of(customer));
            when(passwordEncoder.matches("secret", "hashed")).thenReturn(true);
            when(jwtService.generateToken("alice", "CUSTOMER", "CUS-ABCD1234")).thenReturn("jwt.token");
            when(customerMapper.toDto(customer)).thenReturn(dto(customer));

            LoginResponse response = customerService.login(request());

            assertThat(response.getAccessToken()).isEqualTo("jwt.token");
        }

        @Test
        @DisplayName("login_unknownUsername_throwsUserNotFound")
        void login_unknownUsername_throwsUserNotFound() {
            when(customerRepository.findByUsername("alice")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> customerService.login(request()))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.USER_NOT_FOUND);
        }

        @Test
        @DisplayName("login_wrongPassword_throwsWrongPassword")
        void login_wrongPassword_throwsWrongPassword() {
            Customer customer = activeCustomer();
            when(customerRepository.findByUsername("alice")).thenReturn(Optional.of(customer));
            when(passwordEncoder.matches("secret", "hashed")).thenReturn(false);

            assertThatThrownBy(() -> customerService.login(request()))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.WRONG_PASSWORD);
        }

        @Test
        @DisplayName("login_inactiveCustomer_throwsUnauthenticated")
        void login_inactiveCustomer_throwsUnauthenticated() {
            Customer customer = activeCustomer();
            customer.setStatus(Status.INACTIVE);
            when(customerRepository.findByUsername("alice")).thenReturn(Optional.of(customer));
            when(passwordEncoder.matches("secret", "hashed")).thenReturn(true);

            assertThatThrownBy(() -> customerService.login(request()))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.UNAUTHENTICATED);
        }
    }

    // ─── resetPassword() ─────────────────────────────────────────────────────

    @Nested
    @DisplayName("resetPassword")
    class ResetPassword {

        @Test
        @DisplayName("resetPassword_existingPhone_encodesAndSaves")
        void resetPassword_existingPhone_encodesAndSaves() {
            Customer customer = activeCustomer();
            when(customerRepository.findByPhone("0901234567")).thenReturn(Optional.of(customer));
            when(passwordEncoder.encode("newSecret")).thenReturn("newHashed");
            when(customerRepository.save(any())).thenReturn(customer);

            customerService.resetPassword("0901234567", "newSecret");

            ArgumentCaptor<Customer> cap = ArgumentCaptor.forClass(Customer.class);
            verify(customerRepository).save(cap.capture());
            assertThat(cap.getValue().getPasswordHash()).isEqualTo("newHashed");
        }

        @Test
        @DisplayName("resetPassword_phoneNotFound_throwsCustomerNotFound")
        void resetPassword_phoneNotFound_throwsCustomerNotFound() {
            when(customerRepository.findByPhone("0901234567")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> customerService.resetPassword("0901234567", "newSecret"))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.CUSTOMER_NOT_FOUND);
        }
    }

    // ─── updateProfile() ─────────────────────────────────────────────────────

    @Nested
    @DisplayName("updateProfile")
    class UpdateProfile {

        @Test
        @DisplayName("updateProfile_newEmail_updatesAndSaves")
        void updateProfile_newEmail_updatesAndSaves() {
            Customer customer = activeCustomer();
            when(customerRepository.findByCustomerCode("CUS-ABCD1234")).thenReturn(Optional.of(customer));
            when(customerRepository.existsByEmail("new@example.com")).thenReturn(false);
            when(customerRepository.save(any())).thenReturn(customer);
            when(customerMapper.toDto(customer)).thenReturn(dto(customer));

            UpdateProfileRequest r = new UpdateProfileRequest();
            r.setFullName("Alice Updated");
            r.setEmail("new@example.com");

            customerService.updateProfile("CUS-ABCD1234", r);

            assertThat(customer.getFullName()).isEqualTo("Alice Updated");
            assertThat(customer.getEmail()).isEqualTo("new@example.com");
        }

        @Test
        @DisplayName("updateProfile_duplicateEmail_throwsEmailAlreadyExists")
        void updateProfile_duplicateEmail_throwsEmailAlreadyExists() {
            Customer customer = activeCustomer();
            when(customerRepository.findByCustomerCode("CUS-ABCD1234")).thenReturn(Optional.of(customer));
            when(customerRepository.existsByEmail("taken@example.com")).thenReturn(true);

            UpdateProfileRequest r = new UpdateProfileRequest();
            r.setEmail("taken@example.com");

            assertThatThrownBy(() -> customerService.updateProfile("CUS-ABCD1234", r))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.EMAIL_ALREADY_EXISTS);

            verify(customerRepository, never()).save(any());
        }

        @Test
        @DisplayName("updateProfile_customerNotFound_throws")
        void updateProfile_customerNotFound_throws() {
            when(customerRepository.findByCustomerCode("CUS-ABCD1234")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> customerService.updateProfile("CUS-ABCD1234", new UpdateProfileRequest()))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.CUSTOMER_NOT_FOUND);
        }
    }

    // ─── uploadKyc() ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("uploadKyc")
    class UploadKyc {

        private KycUploadRequest kycRequest() {
            KycUploadRequest r = new KycUploadRequest();
            r.setIdCardNumber("123456789");
            r.setIdCardFrontUrl("http://cdn/front.jpg");
            r.setIdCardBackUrl("http://cdn/back.jpg");
            r.setDrivingLicenseNumber("DL-001");
            r.setDrivingLicenseImageUrl("http://cdn/dl.jpg");
            r.setLicenseClass("B1");
            return r;
        }

        @Test
        @DisplayName("uploadKyc_unverifiedCustomer_setsPendingStatus")
        void uploadKyc_unverifiedCustomer_setsPendingStatus() {
            Customer customer = activeCustomer();
            when(customerRepository.findByCustomerCode("CUS-ABCD1234")).thenReturn(Optional.of(customer));
            when(customerRepository.save(any())).thenReturn(customer);
            when(customerMapper.toDto(customer)).thenReturn(dto(customer));

            customerService.uploadKyc("CUS-ABCD1234", kycRequest());

            assertThat(customer.getKycStatus()).isEqualTo(KycStatus.PENDING);
            assertThat(customer.getIdCardNumber()).isEqualTo("123456789");
        }

        @Test
        @DisplayName("uploadKyc_alreadyVerified_throwsKycAlreadyVerified")
        void uploadKyc_alreadyVerified_throwsKycAlreadyVerified() {
            Customer customer = activeCustomer();
            customer.setKycStatus(KycStatus.VERIFIED);
            when(customerRepository.findByCustomerCode("CUS-ABCD1234")).thenReturn(Optional.of(customer));

            assertThatThrownBy(() -> customerService.uploadKyc("CUS-ABCD1234", kycRequest()))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.KYC_ALREADY_VERIFIED);

            verify(customerRepository, never()).save(any());
        }
    }

    // ─── reviewKyc() ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("reviewKyc")
    class ReviewKyc {

        @Test
        @DisplayName("reviewKyc_approve_setsVerifiedStatus")
        void reviewKyc_approve_setsVerifiedStatus() {
            Customer customer = activeCustomer();
            customer.setKycStatus(KycStatus.PENDING);
            when(customerRepository.findByCustomerCode("CUS-ABCD1234")).thenReturn(Optional.of(customer));
            when(customerRepository.save(any())).thenReturn(customer);
            when(customerMapper.toDto(customer)).thenReturn(dto(customer));

            KycReviewRequest r = new KycReviewRequest();
            r.setApproved(true);

            customerService.reviewKyc("CUS-ABCD1234", r);

            assertThat(customer.getKycStatus()).isEqualTo(KycStatus.VERIFIED);
            assertThat(customer.getKycRejectionReason()).isNull();
        }

        @Test
        @DisplayName("reviewKyc_reject_setsRejectedStatusWithReason")
        void reviewKyc_reject_setsRejectedStatusWithReason() {
            Customer customer = activeCustomer();
            customer.setKycStatus(KycStatus.PENDING);
            when(customerRepository.findByCustomerCode("CUS-ABCD1234")).thenReturn(Optional.of(customer));
            when(customerRepository.save(any())).thenReturn(customer);
            when(customerMapper.toDto(customer)).thenReturn(dto(customer));

            KycReviewRequest r = new KycReviewRequest();
            r.setApproved(false);
            r.setRejectionReason("Documents unclear");

            customerService.reviewKyc("CUS-ABCD1234", r);

            assertThat(customer.getKycStatus()).isEqualTo(KycStatus.REJECTED);
            assertThat(customer.getKycRejectionReason()).isEqualTo("Documents unclear");
        }

        @Test
        @DisplayName("reviewKyc_alreadyVerified_throwsKycAlreadyVerified")
        void reviewKyc_alreadyVerified_throwsKycAlreadyVerified() {
            Customer customer = activeCustomer();
            customer.setKycStatus(KycStatus.VERIFIED);
            when(customerRepository.findByCustomerCode("CUS-ABCD1234")).thenReturn(Optional.of(customer));

            KycReviewRequest r = new KycReviewRequest();
            r.setApproved(true);

            assertThatThrownBy(() -> customerService.reviewKyc("CUS-ABCD1234", r))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.KYC_ALREADY_VERIFIED);

            verify(customerRepository, never()).save(any());
        }
    }
}
