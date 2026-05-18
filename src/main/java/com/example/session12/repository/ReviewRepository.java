package com.example.session12.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.session12.model.entity.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByProductIdOrderByCreatedDateDesc(Long productId);
}
