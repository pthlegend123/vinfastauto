package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.configs.security.JwtService;
import com.graduation.project.ecommerce.vinfastauto.dtos.EmployeeDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.EmployeeRegisterRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.LoginRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.EmployeeLoginResponse;
import com.graduation.project.ecommerce.vinfastauto.entities.Employee;
import com.graduation.project.ecommerce.vinfastauto.enums.EmployeeRole;
import com.graduation.project.ecommerce.vinfastauto.enums.Status;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.mappers.EmployeeMapper;
import com.graduation.project.ecommerce.vinfastauto.repositories.EmployeeRepository;
import com.graduation.project.ecommerce.vinfastauto.services.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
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
class EmployeeServiceImplTest {

    @Mock private EmployeeRepository employeeRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private EmployeeMapper employeeMapper;
    @Mock private JwtService jwtService;

    @InjectMocks private EmployeeServiceImpl employeeService;

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private Employee activeEmployee(EmployeeRole role) {
        return Employee.builder()
                .employeeCode("EMP-ABCD1234")
                .username("bob")
                .passwordHash("hashed")
                .fullName("Bob")
                .phone("0912345678")
                .email("bob@company.com")
                .role(role)
                .status(Status.ACTIVE)
                .build();
    }

    private EmployeeDto dto(Employee e) {
        EmployeeDto d = new EmployeeDto();
        d.setEmployeeCode(e.getEmployeeCode());
        d.setUsername(e.getUsername());
        return d;
    }

    // ─── register() ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("register")
    class Register {

        private EmployeeRegisterRequest request() {
            EmployeeRegisterRequest r = new EmployeeRegisterRequest();
            r.setUsername("bob");
            r.setPassword("secret");
            r.setFullName("Bob");
            r.setEmail("bob@company.com");
            r.setPhone("0912345678");
            r.setRole(EmployeeRole.SALES);
            return r;
        }

        @Test
        @DisplayName("register_uniqueEmployee_createsAndReturnsDto")
        void register_uniqueEmployee_createsAndReturnsDto() {
            when(employeeRepository.existsByUsername("bob")).thenReturn(false);
            when(employeeRepository.existsByPhone("0912345678")).thenReturn(false);
            when(employeeRepository.existsByEmployeeCode(anyString())).thenReturn(false);
            when(passwordEncoder.encode("secret")).thenReturn("hashed");
            Employee saved = activeEmployee(EmployeeRole.SALES);
            when(employeeRepository.save(any())).thenReturn(saved);
            when(employeeMapper.toDto(saved)).thenReturn(dto(saved));

            EmployeeDto result = employeeService.register(request());

            assertThat(result.getEmployeeCode()).isEqualTo("EMP-ABCD1234");
            ArgumentCaptor<Employee> cap = ArgumentCaptor.forClass(Employee.class);
            verify(employeeRepository).save(cap.capture());
            assertThat(cap.getValue().getPasswordHash()).isEqualTo("hashed");
            assertThat(cap.getValue().getEmployeeCode()).startsWith("EMP-");
        }

        @Test
        @DisplayName("register_duplicateUsername_throwsUsernameAlreadyExists")
        void register_duplicateUsername_throwsUsernameAlreadyExists() {
            when(employeeRepository.existsByUsername("bob")).thenReturn(true);

            assertThatThrownBy(() -> employeeService.register(request()))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.USERNAME_ALREADY_EXISTS);

            verify(employeeRepository, never()).save(any());
        }

        @Test
        @DisplayName("register_duplicatePhone_throwsPhoneAlreadyExists")
        void register_duplicatePhone_throwsPhoneAlreadyExists() {
            when(employeeRepository.existsByUsername("bob")).thenReturn(false);
            when(employeeRepository.existsByPhone("0912345678")).thenReturn(true);

            assertThatThrownBy(() -> employeeService.register(request()))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.PHONE_ALREADY_EXISTS);

            verify(employeeRepository, never()).save(any());
        }
    }

    // ─── login() ─────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("login")
    class Login {

        private LoginRequest request() {
            LoginRequest r = new LoginRequest();
            r.setUsername("bob");
            r.setPassword("secret");
            return r;
        }

        @Test
        @DisplayName("login_validCredentials_returnsToken")
        void login_validCredentials_returnsToken() {
            Employee emp = activeEmployee(EmployeeRole.SALES);
            when(employeeRepository.findByUsername("bob")).thenReturn(Optional.of(emp));
            when(passwordEncoder.matches("secret", "hashed")).thenReturn(true);
            when(jwtService.generateToken("bob", "SALES", "EMP-ABCD1234")).thenReturn("jwt.token");
            when(employeeMapper.toDto(emp)).thenReturn(dto(emp));

            EmployeeLoginResponse response = employeeService.login(request());

            assertThat(response.getAccessToken()).isEqualTo("jwt.token");
        }

        @Test
        @DisplayName("login_managerRole_usesManagerRoleInToken")
        void login_managerRole_usesManagerRoleInToken() {
            Employee mgr = activeEmployee(EmployeeRole.MANAGER);
            when(employeeRepository.findByUsername("bob")).thenReturn(Optional.of(mgr));
            when(passwordEncoder.matches("secret", "hashed")).thenReturn(true);
            when(jwtService.generateToken("bob", "MANAGER", "EMP-ABCD1234")).thenReturn("mgr.token");
            when(employeeMapper.toDto(mgr)).thenReturn(dto(mgr));

            EmployeeLoginResponse response = employeeService.login(request());

            assertThat(response.getAccessToken()).isEqualTo("mgr.token");
        }

        @Test
        @DisplayName("login_unknownUsername_throwsUserNotFound")
        void login_unknownUsername_throwsUserNotFound() {
            when(employeeRepository.findByUsername("bob")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.login(request()))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.USER_NOT_FOUND);
        }

        @Test
        @DisplayName("login_wrongPassword_throwsWrongPassword")
        void login_wrongPassword_throwsWrongPassword() {
            Employee emp = activeEmployee(EmployeeRole.SALES);
            when(employeeRepository.findByUsername("bob")).thenReturn(Optional.of(emp));
            when(passwordEncoder.matches("secret", "hashed")).thenReturn(false);

            assertThatThrownBy(() -> employeeService.login(request()))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.WRONG_PASSWORD);
        }

        @Test
        @DisplayName("login_inactiveEmployee_throwsUnauthenticated")
        void login_inactiveEmployee_throwsUnauthenticated() {
            Employee emp = activeEmployee(EmployeeRole.SALES);
            emp.setStatus(Status.INACTIVE);
            when(employeeRepository.findByUsername("bob")).thenReturn(Optional.of(emp));
            when(passwordEncoder.matches("secret", "hashed")).thenReturn(true);

            assertThatThrownBy(() -> employeeService.login(request()))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.UNAUTHENTICATED);
        }
    }

    // ─── changePassword() ────────────────────────────────────────────────────

    @Nested
    @DisplayName("changePassword")
    class ChangePassword {

        @Test
        @DisplayName("changePassword_correctCurrentPassword_encodesAndSaves")
        void changePassword_correctCurrentPassword_encodesAndSaves() {
            Employee emp = activeEmployee(EmployeeRole.SALES);
            when(employeeRepository.findByEmployeeCode("EMP-ABCD1234")).thenReturn(Optional.of(emp));
            when(passwordEncoder.matches("oldSecret", "hashed")).thenReturn(true);
            when(passwordEncoder.encode("newSecret")).thenReturn("newHashed");
            when(employeeRepository.save(any())).thenReturn(emp);

            employeeService.changePassword("EMP-ABCD1234", "oldSecret", "newSecret");

            ArgumentCaptor<Employee> cap = ArgumentCaptor.forClass(Employee.class);
            verify(employeeRepository).save(cap.capture());
            assertThat(cap.getValue().getPasswordHash()).isEqualTo("newHashed");
        }

        @Test
        @DisplayName("changePassword_wrongCurrentPassword_throwsWrongPassword")
        void changePassword_wrongCurrentPassword_throwsWrongPassword() {
            Employee emp = activeEmployee(EmployeeRole.SALES);
            when(employeeRepository.findByEmployeeCode("EMP-ABCD1234")).thenReturn(Optional.of(emp));
            when(passwordEncoder.matches("wrongSecret", "hashed")).thenReturn(false);

            assertThatThrownBy(() -> employeeService.changePassword("EMP-ABCD1234", "wrongSecret", "newSecret"))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.WRONG_PASSWORD);

            verify(employeeRepository, never()).save(any());
        }

        @Test
        @DisplayName("changePassword_employeeNotFound_throwsEmployeeNotFound")
        void changePassword_employeeNotFound_throwsEmployeeNotFound() {
            when(employeeRepository.findByEmployeeCode("EMP-ABCD1234")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.changePassword("EMP-ABCD1234", "old", "new"))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.EMPLOYEE_NOT_FOUND);
        }
    }

    @Nested
    @DisplayName("resetForgotPassword")
    class ResetForgotPassword {

        @Test
        @DisplayName("resetForgotPassword_activeEmployee_encodesAndSaves")
        void resetForgotPassword_activeEmployee_encodesAndSaves() {
            Employee emp = activeEmployee(EmployeeRole.SALES);
            when(employeeRepository.findByPhone("0912345678")).thenReturn(Optional.of(emp));
            when(passwordEncoder.encode("newSecret")).thenReturn("newHashed");
            when(employeeRepository.save(any())).thenReturn(emp);

            employeeService.resetForgotPassword("0912345678", "newSecret");

            ArgumentCaptor<Employee> cap = ArgumentCaptor.forClass(Employee.class);
            verify(employeeRepository).save(cap.capture());
            assertThat(cap.getValue().getPasswordHash()).isEqualTo("newHashed");
        }

        @Test
        @DisplayName("resetForgotPassword_unknownPhone_throwsPhoneNotRegistered")
        void resetForgotPassword_unknownPhone_throwsPhoneNotRegistered() {
            when(employeeRepository.findByPhone("0912345678")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.resetForgotPassword("0912345678", "newSecret"))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.PHONE_NOT_REGISTERED);

            verify(employeeRepository, never()).save(any());
        }

        @Test
        @DisplayName("resetForgotPassword_inactiveEmployee_throwsUnauthenticated")
        void resetForgotPassword_inactiveEmployee_throwsUnauthenticated() {
            Employee emp = activeEmployee(EmployeeRole.SALES);
            emp.setStatus(Status.INACTIVE);
            when(employeeRepository.findByPhone("0912345678")).thenReturn(Optional.of(emp));

            assertThatThrownBy(() -> employeeService.resetForgotPassword("0912345678", "newSecret"))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.UNAUTHENTICATED);

            verify(employeeRepository, never()).save(any());
        }
    }

    // ─── deactivateEmployee() ────────────────────────────────────────────────

    @Nested
    @DisplayName("deactivateEmployee")
    class DeactivateEmployee {

        @Test
        @DisplayName("deactivateEmployee_activeEmployee_setsInactive")
        void deactivateEmployee_activeEmployee_setsInactive() {
            Employee emp = activeEmployee(EmployeeRole.SALES);
            when(employeeRepository.findByEmployeeCode("EMP-ABCD1234")).thenReturn(Optional.of(emp));
            when(employeeRepository.save(any())).thenReturn(emp);

            employeeService.deactivateEmployee("EMP-ABCD1234");

            assertThat(emp.getStatus()).isEqualTo(Status.INACTIVE);
        }

        @Test
        @DisplayName("deactivateEmployee_alreadyInactive_throwsInvalidRequest")
        void deactivateEmployee_alreadyInactive_throwsInvalidRequest() {
            Employee emp = activeEmployee(EmployeeRole.SALES);
            emp.setStatus(Status.INACTIVE);
            when(employeeRepository.findByEmployeeCode("EMP-ABCD1234")).thenReturn(Optional.of(emp));

            assertThatThrownBy(() -> employeeService.deactivateEmployee("EMP-ABCD1234"))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.INVALID_REQUEST);

            verify(employeeRepository, never()).save(any());
        }

        @Test
        @DisplayName("deactivateEmployee_notFound_throwsEmployeeNotFound")
        void deactivateEmployee_notFound_throwsEmployeeNotFound() {
            when(employeeRepository.findByEmployeeCode("EMP-ABCD1234")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.deactivateEmployee("EMP-ABCD1234"))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.EMPLOYEE_NOT_FOUND);
        }
    }

    // ─── activateEmployee() ──────────────────────────────────────────────────

    @Nested
    @DisplayName("activateEmployee")
    class ActivateEmployee {

        @Test
        @DisplayName("activateEmployee_inactiveEmployee_setsActive")
        void activateEmployee_inactiveEmployee_setsActive() {
            Employee emp = activeEmployee(EmployeeRole.SALES);
            emp.setStatus(Status.INACTIVE);
            when(employeeRepository.findByEmployeeCode("EMP-ABCD1234")).thenReturn(Optional.of(emp));
            when(employeeRepository.save(any())).thenReturn(emp);

            employeeService.activateEmployee("EMP-ABCD1234");

            assertThat(emp.getStatus()).isEqualTo(Status.ACTIVE);
        }

        @Test
        @DisplayName("activateEmployee_alreadyActive_throwsInvalidRequest")
        void activateEmployee_alreadyActive_throwsInvalidRequest() {
            Employee emp = activeEmployee(EmployeeRole.SALES);
            when(employeeRepository.findByEmployeeCode("EMP-ABCD1234")).thenReturn(Optional.of(emp));

            assertThatThrownBy(() -> employeeService.activateEmployee("EMP-ABCD1234"))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.INVALID_REQUEST);

            verify(employeeRepository, never()).save(any());
        }

        @Test
        @DisplayName("activateEmployee_notFound_throwsEmployeeNotFound")
        void activateEmployee_notFound_throwsEmployeeNotFound() {
            when(employeeRepository.findByEmployeeCode("EMP-ABCD1234")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.activateEmployee("EMP-ABCD1234"))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.EMPLOYEE_NOT_FOUND);
        }
    }

    // ─── getAllEmployees() ────────────────────────────────────────────────────

    @Nested
    @DisplayName("getAllEmployees")
    class GetAllEmployees {

        private Page<Employee> onePage(Employee e) {
            return new PageImpl<>(List.of(e));
        }

        @Test
        @DisplayName("getAllEmployees_noFilter_callsFindAll")
        void getAllEmployees_noFilter_callsFindAll() {
            Employee emp = activeEmployee(EmployeeRole.SALES);
            when(employeeRepository.findAll(any(Pageable.class))).thenReturn(onePage(emp));
            when(employeeMapper.toDto(emp)).thenReturn(dto(emp));

            var result = employeeService.getAllEmployees(0, 10, null, null);

            assertThat(result.getContent()).hasSize(1);
            verify(employeeRepository).findAll(any(Pageable.class));
        }

        @Test
        @DisplayName("getAllEmployees_roleFilter_callsFindByRole")
        void getAllEmployees_roleFilter_callsFindByRole() {
            Employee emp = activeEmployee(EmployeeRole.SALES);
            when(employeeRepository.findByRole(eq(EmployeeRole.SALES), any(Pageable.class))).thenReturn(onePage(emp));
            when(employeeMapper.toDto(emp)).thenReturn(dto(emp));

            var result = employeeService.getAllEmployees(0, 10, "SALES", null);

            assertThat(result.getContent()).hasSize(1);
            verify(employeeRepository).findByRole(eq(EmployeeRole.SALES), any(Pageable.class));
        }

        @Test
        @DisplayName("getAllEmployees_statusFilter_callsFindByStatus")
        void getAllEmployees_statusFilter_callsFindByStatus() {
            Employee emp = activeEmployee(EmployeeRole.SALES);
            when(employeeRepository.findByStatus(eq(Status.ACTIVE), any(Pageable.class))).thenReturn(onePage(emp));
            when(employeeMapper.toDto(emp)).thenReturn(dto(emp));

            var result = employeeService.getAllEmployees(0, 10, null, "ACTIVE");

            assertThat(result.getContent()).hasSize(1);
            verify(employeeRepository).findByStatus(eq(Status.ACTIVE), any(Pageable.class));
        }

        @Test
        @DisplayName("getAllEmployees_bothFilters_callsFindByRoleAndStatus")
        void getAllEmployees_bothFilters_callsFindByRoleAndStatus() {
            Employee emp = activeEmployee(EmployeeRole.MANAGER);
            when(employeeRepository.findByRoleAndStatus(eq(EmployeeRole.MANAGER), eq(Status.ACTIVE), any(Pageable.class)))
                    .thenReturn(onePage(emp));
            when(employeeMapper.toDto(emp)).thenReturn(dto(emp));

            var result = employeeService.getAllEmployees(0, 10, "MANAGER", "ACTIVE");

            assertThat(result.getContent()).hasSize(1);
            verify(employeeRepository).findByRoleAndStatus(eq(EmployeeRole.MANAGER), eq(Status.ACTIVE), any(Pageable.class));
        }

        @Test
        @DisplayName("getAllEmployees_invalidRoleString_treatsAsNoFilter")
        void getAllEmployees_invalidRoleString_treatsAsNoFilter() {
            Employee emp = activeEmployee(EmployeeRole.SALES);
            when(employeeRepository.findAll(any(Pageable.class))).thenReturn(onePage(emp));
            when(employeeMapper.toDto(emp)).thenReturn(dto(emp));

            employeeService.getAllEmployees(0, 10, "INVALID_ROLE", null);

            verify(employeeRepository).findAll(any(Pageable.class));
        }
    }

    // ─── getEmployeeByCode() ─────────────────────────────────────────────────

    @Nested
    @DisplayName("getEmployeeByCode")
    class GetEmployeeByCode {

        @Test
        @DisplayName("getEmployeeByCode_existingCode_returnsDto")
        void getEmployeeByCode_existingCode_returnsDto() {
            Employee emp = activeEmployee(EmployeeRole.SALES);
            when(employeeRepository.findByEmployeeCode("EMP-ABCD1234")).thenReturn(Optional.of(emp));
            when(employeeMapper.toDto(emp)).thenReturn(dto(emp));

            EmployeeDto result = employeeService.getEmployeeByCode("EMP-ABCD1234");

            assertThat(result.getEmployeeCode()).isEqualTo("EMP-ABCD1234");
        }

        @Test
        @DisplayName("getEmployeeByCode_notFound_throwsEmployeeNotFound")
        void getEmployeeByCode_notFound_throwsEmployeeNotFound() {
            when(employeeRepository.findByEmployeeCode("EMP-ABCD1234")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.getEmployeeByCode("EMP-ABCD1234"))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.EMPLOYEE_NOT_FOUND);
        }
    }
}
