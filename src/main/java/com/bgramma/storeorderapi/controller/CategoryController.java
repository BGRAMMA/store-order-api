package com.bgramma.storeorderapi.controller;

import com.bgramma.storeorderapi.dto.CategoryDto;
import com.bgramma.storeorderapi.dto.CategoryInputDto;
import com.bgramma.storeorderapi.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * 카테고리 생성
     */
    @PostMapping("/api/categories")
    public CategoryDto inputCategory(@RequestBody CategoryInputDto requestDto) {
        return categoryService.inputCategory(requestDto);
    }

    /**
     * 카테고리 전체 조회
     */
    @GetMapping("/api/categories")
    public List<CategoryDto> getAllCategories() {
        return categoryService.getAllCategory();
    }

    /**
     * 카테고리에 메뉴 연결
     */
    @PutMapping("/api/categories/{categoryId}/menus")
    public void linkMenusToCategory(@PathVariable Long categoryId, @RequestBody List<Long> menuIds) {
        categoryService.linkMenusToCategory(categoryId, menuIds);
    }

    /**
     * 카테고리 삭제
     */
    @DeleteMapping("/api/categories/{id}")
    public String deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return id + "번 카테고리가 성공적으로 삭제되었습니다.";
    }
}
