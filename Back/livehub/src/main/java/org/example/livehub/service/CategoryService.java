package org.example.livehub.service;

import lombok.RequiredArgsConstructor;
import org.example.livehub.dto.response.CategoryDto;
import org.example.livehub.entity.Category;
import org.example.livehub.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public List<CategoryDto> getCategoryList() {
        return categoryRepository.findAll().stream().map(category -> CategoryDto.builder().id(category.getId()).name(category.getContents()).build()).toList();
    }

    public Category getCategoryById(long id) {
        return categoryRepository.findAllById(id);
    }
}
