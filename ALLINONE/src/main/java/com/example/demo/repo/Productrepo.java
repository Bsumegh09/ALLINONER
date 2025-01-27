package com.example.demo.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Product;

public interface Productrepo extends JpaRepository<Product,Integer> {
	List<Product> findByIsActiveTrue();
	List<Product> findByCategory(String category);
	List<Product> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String ch, String ch2);
}
