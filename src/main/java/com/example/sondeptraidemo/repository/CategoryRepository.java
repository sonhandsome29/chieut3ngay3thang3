package com.example.sondeptraidemo.repository;

import com.example.sondeptraidemo.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}