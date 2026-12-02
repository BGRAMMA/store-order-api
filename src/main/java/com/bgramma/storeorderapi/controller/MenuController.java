package com.bgramma.storeorderapi.controller;

import com.bgramma.storeorderapi.dto.MenuDto;
import com.bgramma.storeorderapi.dto.MenuInputDto;
import com.bgramma.storeorderapi.dto.MenuOptionDto;
import com.bgramma.storeorderapi.dto.MenuOptionInputDto;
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
    @GetMapping("/api/menus/{menuId}")
    public MenuDto getMenu(@PathVariable Long menuId) {
        return menuService.getMenu(menuId);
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
    @PutMapping("/api/menus/{menuId}")
    public MenuDto updateMenu(@PathVariable Long menuId, @RequestBody MenuInputDto inputDto) {
        return menuService.updateMenu(menuId, inputDto);
    }

    /**
     * 메뉴 삭제
     */
    @DeleteMapping("/api/menus/{menuId}")
    public String deleteMenu(@PathVariable Long menuId) {
        menuService.deleteMenu(menuId);
        return menuId + "번 메뉴가 성공적으로 삭제되었습니다.";
    }

    /**
     * 옵션 생성
     */
    @PostMapping("/api/options")
    public MenuOptionDto inputOption(@RequestBody MenuOptionInputDto inputDto) {
        return menuService.inputOption(inputDto);
    }

    /**
     * 옵션 삭제
     */
    @DeleteMapping("/api/options/{optionId}")
    public String deleteOption(@PathVariable Long optionId) {
        menuService.deleteOption(optionId);
        return optionId + "번 옵션이 성공적으로 삭제되었습니다.";
    }

    /**
     * 메뉴에 옵션 연결
     */
    @PutMapping("/api/menus/{menuId}/options")
    public void linkOptionsToMenu(@PathVariable Long menuId, @RequestBody List<Long> optionIds) {
        menuService.linkOptionsToMenu(menuId, optionIds);
    }
}
