package org.example.livehub.global;

import org.example.livehub.entity.Category;
import org.example.livehub.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {
    @Bean
    public CommandLineRunner initCategories(CategoryRepository categoryRepository) {
        return args -> {
            if (categoryRepository.count() == 0) {
                categoryRepository.save(Category.builder().contents("게임").build());
                categoryRepository.save(Category.builder().contents("토크").build());
                categoryRepository.save(Category.builder().contents("음악").build());
                categoryRepository.save(Category.builder().contents("스포츠").build());
                categoryRepository.save(Category.builder().contents("먹방").build());
                categoryRepository.save(Category.builder().contents("교육").build());
                categoryRepository.save(Category.builder().contents("뷰티").build());
            }
        };
    }
}
