package org.example.livehub.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.livehub.dto.response.CategoryDto;
import org.example.livehub.entity.Category;
import org.example.livehub.repository.CategoryRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;

    /**
     * 캐싱 적용: 카테고리 목록은 자주 변경되지 않으므로 캐싱
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "categories", unless = "#result == null")
    public List<CategoryDto> getCategoryList() {
        log.debug("Fetching category list from database");
        return categoryRepository.findAll().stream()
                .map(category -> CategoryDto.builder()
                        .id(category.getId())
                        .name(category.getContents())
                        .build())
                .toList();
    }

    /**
     * 캐싱 적용: ID로 카테고리 조회
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "category", key = "#id", unless = "#result == null")
    public Category getCategoryById(long id) {
        log.debug("Fetching category with id: {}", id);
        return categoryRepository.findByIdEquals(id);
    }
}
