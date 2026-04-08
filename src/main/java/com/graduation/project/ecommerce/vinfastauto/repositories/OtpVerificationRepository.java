package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Integer> {

    /** Lấy OTP mới nhất chưa được xác thực và còn hạn của một số điện thoại */
    Optional<OtpVerification> findTopByPhoneAndIsVerifiedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
            String phone, LocalDateTime now);

    /** Lấy OTP mới nhất đã được xác thực của một số điện thoại (dùng ở bước 3) */
    Optional<OtpVerification> findTopByPhoneAndIsVerifiedTrueOrderByCreatedAtDesc(String phone);

    /** Xóa toàn bộ OTP cũ (đã hết hạn hoặc đã dùng) của một số điện thoại — gọi trước khi tạo OTP mới */
    @Modifying
    @Query("DELETE FROM OtpVerification o WHERE o.phone = :phone")
    void deleteAllByPhone(@Param("phone") String phone);

    /** Xóa các bản ghi đã hết hạn (dùng cho scheduled cleanup) */
    @Modifying
    @Query("DELETE FROM OtpVerification o WHERE o.expiresAt < :now")
    void deleteAllExpiredBefore(@Param("now") LocalDateTime now);
}
