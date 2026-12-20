package com.qinghe.mall.repo;

import com.qinghe.mall.domain.CouponUsage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CouponUsageRepository extends JpaRepository<CouponUsage, Long> {

    boolean existsByUserIdAndCouponId(Long userId, Long couponId);

    Optional<CouponUsage> findByUserIdAndCouponId(Long userId, Long couponId);

    void deleteByOrderId(Long orderId);
}
