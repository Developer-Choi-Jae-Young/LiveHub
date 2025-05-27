package org.example.livehub.repository;

import org.example.livehub.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    public Category findAllById(long id);
}
