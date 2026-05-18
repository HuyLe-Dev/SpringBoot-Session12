package com.example.session12.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.session12.model.entity.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    // Tự động sinh SQL lấy danh sách đơn theo ID người dùng
    List<Order> findByUserIdOrderByCreatedDateDesc(Long userId);

    // 1. Kiểm tra xem User đã mua Product này và đơn đã hoàn thành chưa?
    @Query("SELECT COUNT(o) > 0 FROM Order o JOIN o.orderItems i " +
           "WHERE o.user.id = :userId AND i.product.id = :productId AND o.status = 'DELIVERED'")
    boolean hasUserPurchasedProduct(@Param("userId") Long userId, @Param("productId") Long productId);

    // 2. Tính tổng doanh thu theo khoảng thời gian (Chỉ tính đơn DELIVERED)
    // Dùng COALESCE để nếu không có đơn nào thì trả về 0 thay vì null
    @Query("SELECT COALESCE(SUM(o.totalMoney), 0) FROM Order o " +
           "WHERE o.status = 'DELIVERED' AND o.createdDate >= :startDate AND o.createdDate <= :endDate")
    BigDecimal calculateRevenue(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
