package com.bgramma.storeorderapi.controller;

import com.bgramma.storeorderapi.dto.MenuDto;
import com.bgramma.storeorderapi.dto.MenuInputDto;
import com.bgramma.storeorderapi.entity.Menu;
import com.bgramma.storeorderapi.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    /**
     * 전체 메뉴 조회
     */
    @GetMapping("/api/menus")
    public List<MenuDto> getAllMenus() {
        return menuService.getAllMenus();
    }

    /**
     * 카테고리 별 메뉴 조회
     */
    @GetMapping("/api/categories/{categoryId}/menus")
    public List<MenuDto> getMenusByCategoryId(@PathVariable Long categoryId) {
        return menuService.getMenusByCategory(categoryId);
    }

    /**
     * 메뉴 단건 조회
     */
    @GetMapping("/api/menus/{id}")
    public MenuDto getMenu(@PathVariable Long id) {
        return menuService.getMenu(id);
    }

    /**
     * 메뉴 생성
     */
    @PostMapping("/api/menus")
    public MenuDto inputMenu(@RequestBody MenuInputDto inputDto) {
        return menuService.inputMenu(inputDto);
    }

    /**
     * 메뉴 수정
     */
    @PutMapping("/api/menus/{id}")
    public Menu updateMenu(@PathVariable Long id, @RequestBody MenuInputDto inputDto) {
        return menuService.updateMenu(id, inputDto);
    }

    /**
     * 메뉴 삭제
     */
    @DeleteMapping("/api/menus/{id}")
    public String deleteMenu(@PathVariable Long id) {
        menuService.deleteMenu(id);
        return id + "번 메뉴가 성공적으로 삭제되었습니다.";
    }

    /**
     * 메뉴에 옵션 연결
     */
    @PutMapping("/api/menus/{categoryId}/options")
    public void linkOptionsToMenu(@PathVariable Long menuId, @RequestBody List<Long> optionIds) {
        menuService.linkOptionsToMenu(menuId, optionIds);
    }
}
