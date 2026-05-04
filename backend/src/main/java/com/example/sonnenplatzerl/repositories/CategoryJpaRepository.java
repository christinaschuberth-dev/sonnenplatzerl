package com.example.sonnenplatzerl.repositories;

import com.example.sonnenplatzerl.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryJpaRepository extends JpaRepository<Category, Integer> {
    Optional<Category> findByName(String name);
}
