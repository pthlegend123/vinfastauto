package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.CustomerDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OtpSendRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.OtpVerifyRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.PhoneRegisterRequest;
import com.graduation.project.ecommerce.vinfastauto.entities.Customer;
import com.graduation.project.ecommerce.vinfastauto.entities.OtpVerification;
import com.graduation.project.ecommerce.vinfastauto.enums.OtpPurpose;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.CustomerMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.CustomerRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.EmployeeRepository;
import com.graduation.project.ecommerce.vinfastauto.repositories.OtpVerificationRepository;
import com.graduation.project.ecommerce.vinfastauto.services.impl.OtpServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OtpServiceImplTest {

    @Mock private OtpVerificationRepository otpRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private CustomerMapper customerMapper;
    @Mock private TelegramService telegramService;

    @InjectMocks
    private OtpServiceImpl otpService;

    // ─────────────────────────────────────────────────────────────────────────
    // sendOtp (customer registration)
    // ─────────────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("sendOtp — customer registration")
    class SendOtp {

        @Test
        @DisplayName("throws PHONE_ALREADY_EXISTS when phone is already registered")
        void throwsWhenPhoneRegistered() {
            OtpSendRequest req = new OtpSendRequest();
            req.setPhone("0901234567");
            when(customerRepository.existsByPhone("0901234567")).thenReturn(true);

            assertThatThrownBy(() -> otpService.sendOtp(req))
                    .isInstanceOf(AppException.class)
                    .satisfies(e -> assertThat(((AppException) e).getErrorCode())
                            .isEqualTo(ErrorCode.PHONE_ALREADY_EXISTS));

            verify(otpRepository, never()).save(any());
        }

        @Test
        @DisplayName("saves OTP record with REGISTER purpose and 5-min expiry when phone is new")
        void savesOtpForNewPhone() {
            OtpSendRequest req = new OtpSendRequest();
            req.setPhone("0901234567");
            when(customerRepository.existsByPhone("0901234567")).thenReturn(false);
            when(otpRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            otpService.sendOtp(req);

            ArgumentCaptor<OtpVerification> captor = ArgumentCaptor.forClass(OtpVerification.class);
            verify(otpRepository).save(captor.capture());

            OtpVerification saved = captor.getValue();
            assertThat(saved.getPhone()).isEqualTo("0901234567");
            assertThat(saved.getPurpose()).isEqualTo(OtpPurpose.REGISTER);
            assertThat(saved.getIsVerified()).isFalse();
            assertThat(saved.getExpiresAt()).isAfter(LocalDateTime.now().plusMinutes(4));
            assertThat(saved.getOtpCode()).hasSize(6).matches("\\d{6}");
        }

        @Test
        @DisplayName("deletes old REGISTER OTPs before saving a new one")
        void deletesOldOtps() {
            OtpSendRequest req = new OtpSendRequest();
            req.setPhone("0909999999");
            when(customerRepository.existsByPhone("0909999999")).thenReturn(false);
            when(otpRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            otpService.sendOtp(req);

            verify(otpRepository).deleteAllByPhoneAndPurpose("0909999999", OtpPurpose.REGISTER);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // verifyOtp (customer registration)
    // ─────────────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("verifyOtp — customer registration")
    class VerifyOtp {

        @Test
        @DisplayName("marks OTP as verified when code matches")
        void marksVerified() {
            OtpVerification otp = OtpVerification.builder()
                    .phone("0901234567")
                    .otpCode("123456")
                    .purpose(OtpPurpose.REGISTER)
                    .isVerified(false)
                    .expiresAt(LocalDateTime.now().plusMinutes(5))
                    .build();

            when(otpRepository.findTopByPhoneAndPurposeAndIsVerifiedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
                    eq("0901234567"), eq(OtpPurpose.REGISTER), any()))
                    .thenReturn(Optional.of(otp));

            OtpVerifyRequest req = new OtpVerifyRequest();
            req.setPhone("0901234567");
            req.setOtpCode("123456");

            otpService.verifyOtp(req);

            assertThat(otp.getIsVerified()).isTrue();
            verify(otpRepository).save(otp);
        }

        @Test
        @DisplayName("throws OTP_INVALID when code does not match")
        void throwsOnWrongCode() {
            OtpVerification otp = OtpVerification.builder()
                    .phone("0901234567")
                    .otpCode("999999")
                    .purpose(OtpPurpose.REGISTER)
                    .isVerified(false)
                    .expiresAt(LocalDateTime.now().plusMinutes(5))
                    .build();

            when(otpRepository.findTopByPhoneAndPurposeAndIsVerifiedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
                    eq("0901234567"), eq(OtpPurpose.REGISTER), any()))
                    .thenReturn(Optional.of(otp));

            OtpVerifyRequest req = new OtpVerifyRequest();
            req.setPhone("0901234567");
            req.setOtpCode("000000");

            assertThatThrownBy(() -> otpService.verifyOtp(req))
                    .isInstanceOf(AppException.class)
                    .satisfies(e -> assertThat(((AppException) e).getErrorCode())
                            .isEqualTo(ErrorCode.OTP_INVALID));
        }

        @Test
        @DisplayName("throws OTP_NOT_FOUND when no active OTP exists (expired or already verified)")
        void throwsWhenNoActiveOtp() {
            when(otpRepository.findTopByPhoneAndPurposeAndIsVerifiedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
                    any(), any(), any()))
                    .thenReturn(Optional.empty());

            OtpVerifyRequest req = new OtpVerifyRequest();
            req.setPhone("0901234567");
            req.setOtpCode("123456");

            assertThatThrownBy(() -> otpService.verifyOtp(req))
                    .isInstanceOf(AppException.class)
                    .satisfies(e -> assertThat(((AppException) e).getErrorCode())
                            .isEqualTo(ErrorCode.OTP_NOT_FOUND));
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // registerAfterVerify
    // ─────────────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("registerAfterVerify")
    class RegisterAfterVerify {

        @Test
        @DisplayName("creates customer and deletes OTP when phone is verified")
        void registersCustomer() {
            OtpVerification verified = OtpVerification.builder()
                    .phone("0901234567")
                    .purpose(OtpPurpose.REGISTER)
                    .isVerified(true)
                    .build();
            Customer saved = Customer.builder()
                    .customerCode("CUS-ABCD1234")
                    .phone("0901234567")
                    .fullName("Nguyen Van A")
                    .build();
            CustomerDto dto = CustomerDto.builder().customerCode("CUS-ABCD1234").build();

            when(otpRepository.findTopByPhoneAndPurposeAndIsVerifiedTrueOrderByCreatedAtDesc(
                    "0901234567", OtpPurpose.REGISTER))
                    .thenReturn(Optional.of(verified));
            when(customerRepository.existsByPhone("0901234567")).thenReturn(false);
            when(customerRepository.existsByCustomerCode(any())).thenReturn(false);
            when(passwordEncoder.encode("password123")).thenReturn("hashed");
            when(customerRepository.save(any())).thenReturn(saved);
            when(customerMapper.toDto(saved)).thenReturn(dto);

            PhoneRegisterRequest req = new PhoneRegisterRequest();
            req.setPhone("0901234567");
            req.setFullName("Nguyen Van A");
            req.setPassword("password123");

            CustomerDto result = otpService.registerAfterVerify(req);

            assertThat(result.getCustomerCode()).isEqualTo("CUS-ABCD1234");
            verify(otpRepository).delete(verified);
        }

        @Test
        @DisplayName("throws OTP_NOT_VERIFIED when no verified OTP exists")
        void throwsWhenNotVerified() {
            when(otpRepository.findTopByPhoneAndPurposeAndIsVerifiedTrueOrderByCreatedAtDesc(
                    any(), any()))
                    .thenReturn(Optional.empty());

            PhoneRegisterRequest req = new PhoneRegisterRequest();
            req.setPhone("0901234567");
            req.setFullName("Test");
            req.setPassword("pass");

            assertThatThrownBy(() -> otpService.registerAfterVerify(req))
                    .isInstanceOf(AppException.class)
                    .satisfies(e -> assertThat(((AppException) e).getErrorCode())
                            .isEqualTo(ErrorCode.OTP_NOT_VERIFIED));
        }

        @Test
        @DisplayName("throws PHONE_ALREADY_EXISTS on race condition after verification")
        void throwsOnRaceCondition() {
            OtpVerification verified = OtpVerification.builder()
                    .phone("0901234567")
                    .purpose(OtpPurpose.REGISTER)
                    .isVerified(true)
                    .build();
            when(otpRepository.findTopByPhoneAndPurposeAndIsVerifiedTrueOrderByCreatedAtDesc(
                    "0901234567", OtpPurpose.REGISTER))
                    .thenReturn(Optional.of(verified));
            when(customerRepository.existsByPhone("0901234567")).thenReturn(true);

            PhoneRegisterRequest req = new PhoneRegisterRequest();
            req.setPhone("0901234567");
            req.setFullName("Test");
            req.setPassword("pass");

            assertThatThrownBy(() -> otpService.registerAfterVerify(req))
                    .isInstanceOf(AppException.class)
                    .satisfies(e -> assertThat(((AppException) e).getErrorCode())
                            .isEqualTo(ErrorCode.PHONE_ALREADY_EXISTS));
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // sendForgotPasswordOtp (customer)
    // ─────────────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("sendForgotPasswordOtp — customer")
    class SendForgotPasswordOtp {

        @Test
        @DisplayName("throws PHONE_NOT_REGISTERED when phone is not a customer phone")
        void throwsWhenPhoneUnknown() {
            when(customerRepository.existsByPhone("0909999999")).thenReturn(false);

            assertThatThrownBy(() -> otpService.sendForgotPasswordOtp("0909999999"))
                    .isInstanceOf(AppException.class)
                    .satisfies(e -> assertThat(((AppException) e).getErrorCode())
                            .isEqualTo(ErrorCode.PHONE_NOT_REGISTERED));

            verify(otpRepository, never()).save(any());
        }

        @Test
        @DisplayName("saves FORGOT_PASSWORD OTP when phone is registered")
        void savesOtpForRegisteredPhone() {
            when(customerRepository.existsByPhone("0901234567")).thenReturn(true);
            when(otpRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            otpService.sendForgotPasswordOtp("0901234567");

            ArgumentCaptor<OtpVerification> captor = ArgumentCaptor.forClass(OtpVerification.class);
            verify(otpRepository).save(captor.capture());

            OtpVerification saved = captor.getValue();
            assertThat(saved.getPurpose()).isEqualTo(OtpPurpose.CUSTOMER_FORGOT_PASSWORD);
            assertThat(saved.getPhone()).isEqualTo("0901234567");
            assertThat(saved.getOtpCode()).matches("\\d{6}");
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // verifyForgotPasswordOtp (customer)
    // ─────────────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("verifyForgotPasswordOtp — customer")
    class VerifyForgotPasswordOtp {

        @Test
        @DisplayName("marks OTP as verified when code matches")
        void verifies() {
            OtpVerification otp = OtpVerification.builder()
                    .phone("0901234567")
                    .otpCode("654321")
                    .purpose(OtpPurpose.CUSTOMER_FORGOT_PASSWORD)
                    .isVerified(false)
                    .expiresAt(LocalDateTime.now().plusMinutes(5))
                    .build();

            when(otpRepository.findTopByPhoneAndPurposeAndIsVerifiedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
                    eq("0901234567"), eq(OtpPurpose.CUSTOMER_FORGOT_PASSWORD), any()))
                    .thenReturn(Optional.of(otp));

            otpService.verifyForgotPasswordOtp("0901234567", "654321");

            assertThat(otp.getIsVerified()).isTrue();
            verify(otpRepository).save(otp);
        }

        @Test
        @DisplayName("throws OTP_INVALID when code is wrong")
        void throwsOnWrongCode() {
            OtpVerification otp = OtpVerification.builder()
                    .phone("0901234567")
                    .otpCode("654321")
                    .purpose(OtpPurpose.CUSTOMER_FORGOT_PASSWORD)
                    .isVerified(false)
                    .expiresAt(LocalDateTime.now().plusMinutes(5))
                    .build();

            when(otpRepository.findTopByPhoneAndPurposeAndIsVerifiedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
                    eq("0901234567"), eq(OtpPurpose.CUSTOMER_FORGOT_PASSWORD), any()))
                    .thenReturn(Optional.of(otp));

            assertThatThrownBy(() -> otpService.verifyForgotPasswordOtp("0901234567", "000000"))
                    .isInstanceOf(AppException.class)
                    .satisfies(e -> assertThat(((AppException) e).getErrorCode())
                            .isEqualTo(ErrorCode.OTP_INVALID));
        }
    }

    @Nested
    @DisplayName("employee forgot password OTP")
    class EmployeeForgotPasswordOtp {

        @Test
        @DisplayName("sendEmployeeForgotPasswordOtp_unknownPhone_throwsPhoneNotRegistered")
        void sendEmployeeForgotPasswordOtp_unknownPhone_throwsPhoneNotRegistered() {
            when(employeeRepository.existsByPhone("0909999999")).thenReturn(false);

            assertThatThrownBy(() -> otpService.sendEmployeeForgotPasswordOtp("0909999999"))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.PHONE_NOT_REGISTERED);

            verify(otpRepository, never()).save(any());
        }

        @Test
        @DisplayName("sendEmployeeForgotPasswordOtp_registeredPhone_savesEmployeePurpose")
        void sendEmployeeForgotPasswordOtp_registeredPhone_savesEmployeePurpose() {
            when(employeeRepository.existsByPhone("0912345678")).thenReturn(true);
            when(otpRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            otpService.sendEmployeeForgotPasswordOtp("0912345678");

            ArgumentCaptor<OtpVerification> captor = ArgumentCaptor.forClass(OtpVerification.class);
            verify(otpRepository).save(captor.capture());

            OtpVerification saved = captor.getValue();
            assertThat(saved.getPhone()).isEqualTo("0912345678");
            assertThat(saved.getPurpose()).isEqualTo(OtpPurpose.EMPLOYEE_FORGOT_PASSWORD);
            assertThat(saved.getOtpCode()).matches("\\d{6}");
            verify(otpRepository).deleteAllByPhoneAndPurpose(
                    "0912345678", OtpPurpose.EMPLOYEE_FORGOT_PASSWORD);
        }

        @Test
        @DisplayName("verifyEmployeeForgotPasswordOtp_matchingCode_marksVerified")
        void verifyEmployeeForgotPasswordOtp_matchingCode_marksVerified() {
            OtpVerification otp = OtpVerification.builder()
                    .phone("0912345678")
                    .otpCode("123456")
                    .purpose(OtpPurpose.EMPLOYEE_FORGOT_PASSWORD)
                    .isVerified(false)
                    .expiresAt(LocalDateTime.now().plusMinutes(5))
                    .build();

            when(otpRepository.findTopByPhoneAndPurposeAndIsVerifiedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
                    eq("0912345678"), eq(OtpPurpose.EMPLOYEE_FORGOT_PASSWORD), any()))
                    .thenReturn(Optional.of(otp));

            otpService.verifyEmployeeForgotPasswordOtp("0912345678", "123456");

            assertThat(otp.getIsVerified()).isTrue();
            verify(otpRepository).save(otp);
        }

        @Test
        @DisplayName("verifyEmployeeForgotPasswordOtp_wrongCode_throwsOtpInvalid")
        void verifyEmployeeForgotPasswordOtp_wrongCode_throwsOtpInvalid() {
            OtpVerification otp = OtpVerification.builder()
                    .phone("0912345678")
                    .otpCode("123456")
                    .purpose(OtpPurpose.EMPLOYEE_FORGOT_PASSWORD)
                    .isVerified(false)
                    .expiresAt(LocalDateTime.now().plusMinutes(5))
                    .build();

            when(otpRepository.findTopByPhoneAndPurposeAndIsVerifiedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
                    eq("0912345678"), eq(OtpPurpose.EMPLOYEE_FORGOT_PASSWORD), any()))
                    .thenReturn(Optional.of(otp));

            assertThatThrownBy(() -> otpService.verifyEmployeeForgotPasswordOtp("0912345678", "000000"))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.OTP_INVALID);
        }

        @Test
        @DisplayName("consumeVerifiedEmployeeForgotPasswordOtp_verifiedOtp_deletesOtp")
        void consumeVerifiedEmployeeForgotPasswordOtp_verifiedOtp_deletesOtp() {
            OtpVerification verified = OtpVerification.builder()
                    .phone("0912345678")
                    .purpose(OtpPurpose.EMPLOYEE_FORGOT_PASSWORD)
                    .isVerified(true)
                    .build();
            when(otpRepository.findTopByPhoneAndPurposeAndIsVerifiedTrueOrderByCreatedAtDesc(
                    "0912345678", OtpPurpose.EMPLOYEE_FORGOT_PASSWORD))
                    .thenReturn(Optional.of(verified));

            otpService.consumeVerifiedEmployeeForgotPasswordOtp("0912345678");

            verify(otpRepository).delete(verified);
        }
    }

}
