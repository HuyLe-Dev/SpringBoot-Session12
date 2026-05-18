package com.example.session12.service;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.session12.model.dto.ReviewRequest;
import com.example.session12.model.entity.Product;
import com.example.session12.model.entity.Review;
import com.example.session12.model.entity.User;
import com.example.session12.repository.OrderRepository;
import com.example.session12.repository.ProductRepository;
import com.example.session12.repository.ReviewRepository;
import com.example.session12.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public Review createReview(ReviewRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow();

        // LOGIC CHẶN REVIEW ẢO: Kiểm tra lịch sử mua hàng
        boolean isPurchased = orderRepository.hasUserPurchasedProduct(user.getId(), request.getProductId());
        if (!isPurchased) {
            throw new RuntimeException("Bạn phải mua sản phẩm này và đơn hàng giao thành công mới được đánh giá!");
        }

        Product product = productRepository.findById(request.getProductId()).orElseThrow();

        Review review = new Review();
        review.setUser(user);
        review.setProduct(product);
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        return reviewRepository.save(review);
    }

    public List<Review> getReviewsByProduct(Long productId) {
        return reviewRepository.findByProductIdOrderByCreatedDateDesc(productId);
    }
}
