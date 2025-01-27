package com.example.demo.repo;


import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.model.Category;
public interface categoryrepo extends JpaRepository<Category, Integer> {

		public Boolean existsByName(String name);

		public List<Category> findByIsActiveTrue();

	}