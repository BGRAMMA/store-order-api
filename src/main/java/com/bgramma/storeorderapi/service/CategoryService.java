package com.bgramma.storeorderapi.service;

import com.bgramma.storeorderapi.dto.CategoryDto;
import com.bgramma.storeorderapi.dto.CategoryInputDto;
import com.bgramma.storeorderapi.entity.Category;
import com.bgramma.storeorderapi.entity.Menu;
import com.bgramma.storeorderapi.repository.CategoryRepository;
import com.bgramma.storeorderapi.repository.MenuRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final MenuRepository menuRepository;

    /**
     * 카테고리 생성
     */
    public CategoryDto inputCategory(CategoryInputDto requestDto) {
        Category category = new Category(requestDto.getName());
        categoryRepository.save(category);

        return new CategoryDto(category.getId(), category.getName());
    }

    /**
     * 카테고리 전체 조회
     */
    public List<CategoryDto> getAllCategory() {
        List<Category> categories = categoryRepository.findAll();
        List<CategoryDto> dtos = new ArrayList<>();

        for ( Category category : categories ) {
            CategoryDto categoryDto = new CategoryDto(category.getId(), category.getName());
            dtos.add(categoryDto);
        }

        return dtos;

    }

    /**
     * 카테고리에 메뉴 연결
     */
    @Transactional
    public void linkMenusToCategory(Long categoryId, List<Long> menuIds) {

        Category category = findCategoryEntity(categoryId);

        List<Menu> menuList = menuRepository.findByCategory(category);

        // 초기화
        for ( Menu menu : menuList ) {
            menu.updateCategory(null);
        }

        List<Menu> newMenus = menuRepository.findAllById(menuIds);
        for ( Menu menu : newMenus ) {
            menu.updateCategory(category);
        }
    }

    /**
     * 카테고리 삭제
     */
    public void deleteCategory(Long id) {
        Category category = findCategoryEntity(id);

        categoryRepository.delete(category);
    }

    /**
     * Category Enttiy 가져오기
     */
    private Category findCategoryEntity(Long id) {
        return categoryRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("존재하지 않는 카테고리 입니다. Category ID : " + id)
        );
    }
}
