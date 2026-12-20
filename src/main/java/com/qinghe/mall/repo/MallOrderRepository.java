package com.qinghe.mall.repo;

import com.qinghe.mall.domain.MallOrder;
import com.qinghe.mall.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MallOrderRepository extends JpaRepository<MallOrder, Long> {

    @Query("select distinct o from MallOrder o left join fetch o.items where o.user.id = :userId order by o.createdAt desc")
    List<MallOrder> findByUserId(@Param("userId") Long userId);

    @Query("select distinct o from MallOrder o left join fetch o.items join fetch o.user where o.id = :id")
    Optional<MallOrder> findDetail(@Param("id") Long id);

    @Query("select distinct o from MallOrder o left join fetch o.items join fetch o.user order by o.createdAt desc")
    List<MallOrder> findAllDetail();

    @Query("select distinct o from MallOrder o left join fetch o.items join fetch o.user where o.status = :status order by o.createdAt desc")
    List<MallOrder> findByStatusDetail(@Param("status") OrderStatus status);

    long countByCreatedAtGreaterThanEqual(LocalDateTime start);

    long countByStatus(OrderStatus status);

    @Query("select coalesce(sum(o.payAmount), 0) from MallOrder o where o.paidAt >= :start and o.status <> com.qinghe.mall.domain.OrderStatus.CANCELLED")
    BigDecimal sumPaidSince(@Param("start") LocalDateTime start);
}
