package com.bgramma.storeorderapi.service;

import com.bgramma.storeorderapi.dto.MenuDto;
import com.bgramma.storeorderapi.dto.MenuInputDto;
import com.bgramma.storeorderapi.dto.MenuOptionDto;
import com.bgramma.storeorderapi.dto.MenuOptionInputDto;
import com.bgramma.storeorderapi.entity.Menu;
import com.bgramma.storeorderapi.entity.MenuOption;
import com.bgramma.storeorderapi.repository.MenuOptionRepository;
import com.bgramma.storeorderapi.repository.MenuRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MenuService {

    private final MenuRepository menuRepository;
    private final MenuOptionRepository optionRepository;

    /**
     * 메뉴 등록
     */
    public MenuDto inputMenu(MenuInputDto requestDto) {
        Menu menu = new Menu(requestDto.getName(), requestDto.getPrice());
        menuRepository.save(menu);

        return convertToDto(menu);
    }

    /**
     * 메뉴 전체 조회
     */
    public List<MenuDto> getAllMenus() {
        List<Menu> menuList = menuRepository.findAll();
        List<MenuDto> dtoList = new ArrayList<>();

        for ( Menu menu : menuList ) dtoList.add(convertToDto(menu));

        return dtoList;
    }

    /**
     * 카테고리 별 메뉴 조회
     */
    public List<MenuDto> getMenusByCategory(Long categoryId) {
        List<Menu> menus = menuRepository.findByCategoryIdWithOption(categoryId);

        List<MenuDto> menuDtos = new ArrayList<>();

        for ( Menu menu : menus ) {
            MenuDto menuDto = convertToDto(menu);
            menuDtos.add(menuDto);
        }

        return menuDtos;
    }

    /**
     * 메뉴 단건 조회
     */
    public MenuDto getMenu(Long id) {
        Menu menu = menuRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("존재하지 않는 메뉴 입니다. Menu id : " + id));

        return convertToDto(menu);
    }

    /**
     * 메뉴 업데이트
     */
    @Transactional
    public MenuDto updateMenu(Long id, MenuInputDto inputDto) {
        Menu menu = findMenuEntity(id);
        menu.update(inputDto.getName(), inputDto.getPrice());
        return convertToDto(menu);
    }

    /**
     * 메뉴 삭제
     */
    public void deleteMenu(Long id) {
        Menu menu = findMenuEntity(id);
        menuRepository.delete(menu);
    }


    /**
     * 옵션 생성
     */
    public MenuOptionDto inputOption(MenuOptionInputDto inputDto){
        MenuOption option = new MenuOption(inputDto.getName(), inputDto.getPrice());
        optionRepository.save(option);

        return new MenuOptionDto(option.getId(), option.getName(), option.getPrice());
    }

    /**
     * 옵션 삭제
     */
    public void deleteOption(Long id) {
        MenuOption option = findOptionEntity(id);

        optionRepository.delete(option);
    }

    /**
     * 옵션 업데이트
     */
    @Transactional
    public MenuOptionDto updateOption(Long id, MenuOptionDto inputDto) {
        MenuOption option = findOptionEntity(id);
        option.updateOption(inputDto.getName(), inputDto.getPrice());

        return null;
    }

    /**
     * 메뉴에 옵션 연결
     */
    @Transactional
    public void linkOptionsToMenu(Long menuId, List<Long> optionIds) {

        Menu menu = findMenuEntity(menuId);

        List<MenuOption> optionList = optionRepository.findByMenu(menu);

        for ( MenuOption option : optionList ) {
            option.updateMenu(null);
        }

        List<MenuOption> newOptions = optionRepository.findAllById(optionIds);

        for ( MenuOption option : newOptions ) {
            option.updateMenu(menu);
        }
    }

    /**
     * Menu Entity 가져오기
     */
    private Menu findMenuEntity(Long id) {
        return menuRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("존재하지 않는 메뉴 입니다. Menu id : " + id));
    }

    /**
     * Menu Option Entity 가져오기
     */
    private MenuOption findOptionEntity(Long id) {
        return optionRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("존재하지 않는 옵션 입니다. Option id : " + id));
    }

    /**
     *  Menu -> MenuDTO 변환
     */
    private MenuDto convertToDto(Menu menu) {
        List<MenuOptionDto> optionDtos = new ArrayList<>();

        for ( MenuOption option : menu.getOptions() ) {
            MenuOptionDto optionDto = new MenuOptionDto(option.getId(), option.getName(), option.getPrice());

            optionDtos.add(optionDto);
        }

        return new MenuDto(menu.getId(), menu.getName(), menu.getPrice(), optionDtos);
    }
}
