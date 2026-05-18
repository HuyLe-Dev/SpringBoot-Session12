package com.example.session12.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.session12.model.dto.OrderRequest;
import com.example.session12.model.entity.Order;
import com.example.session12.model.entity.OrderItem;
import com.example.session12.model.entity.Product;
import com.example.session12.model.entity.User;
import com.example.session12.model.enums.OrderStatus;
import com.example.session12.repository.OrderRepository;
import com.example.session12.repository.ProductRepository;
import com.example.session12.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    // Hàm tiện ích: Lấy User đang đăng nhập từ Token
    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
    }

    // 1. Đặt hàng
    @Transactional // QUAN TRỌNG: Lỗi bất kỳ chỗ nào sẽ Rollback toàn bộ DB
    public Order createOrder(OrderRequest request) {
        User currentUser = getCurrentUser();
        Order order = new Order();
        order.setUser(currentUser);
        
        BigDecimal totalMoney = BigDecimal.ZERO;

        for (var itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(itemReq.getQuantity());
            orderItem.setPriceBuy(product.getPrice()); // LẤY GIÁ TỪ DB CHỨ KHÔNG LẤY TỪ REQUEST

            // Cộng dồn tiền: totalMoney = totalMoney + (price * quantity)
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalMoney = totalMoney.add(itemTotal);

            order.getOrderItems().add(orderItem);
        }

        order.setTotalMoney(totalMoney);
        return orderRepository.save(order); // Nhờ CascadeType.ALL, lệnh save Order này sẽ save luôn cả List OrderItem
    }

    // 2. Lấy lịch sử đơn hàng cá nhân
    public List<Order> getMyOrders() {
        User currentUser = getCurrentUser();
        return orderRepository.findByUserIdOrderByCreatedDateDesc(currentUser.getId());
    }

    // 3. Lấy tất cả (Cho Admin/Staff)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // 4. Đổi trạng thái (Cho Staff)
    public Order updateStatus(Long id, String newStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));
        
        // Chuyển String thành Enum
        order.setStatus(OrderStatus.valueOf(newStatus.toUpperCase()));
        return orderRepository.save(order);
    }
}