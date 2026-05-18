package com.example.session12.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.session12.model.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
}
