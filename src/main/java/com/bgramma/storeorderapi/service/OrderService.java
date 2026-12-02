package com.bgramma.storeorderapi.service;

import com.bgramma.storeorderapi.dto.OrderDto;
import com.bgramma.storeorderapi.dto.OrderInputDto;
import com.bgramma.storeorderapi.dto.OrderOptionDto;
import com.bgramma.storeorderapi.dto.OrderOptionInputDto;
import com.bgramma.storeorderapi.entity.Menu;
import com.bgramma.storeorderapi.entity.MenuOption;
import com.bgramma.storeorderapi.entity.Order;
import com.bgramma.storeorderapi.entity.OrderOption;
import com.bgramma.storeorderapi.repository.MenuOptionRepository;
import com.bgramma.storeorderapi.repository.MenuRepository;
import com.bgramma.storeorderapi.repository.OrderOptionRepository;
import com.bgramma.storeorderapi.repository.OrderRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final MenuRepository menuRepository;
    private final OrderOptionRepository orderOptionRepository;
    private final MenuOptionRepository menuOptionRepository;

    /**
     * 주문 생성
     */
    @Transactional
    public List<OrderDto> inputOrder(List<OrderInputDto> requestOrder) {

        List<OrderDto> dtoList = new ArrayList<>();

        for ( OrderInputDto inputDto : requestOrder ) {

            int optionPriceSum = 0;
            int totalPrice = 0;

            List<MenuOption> menuOptions = new ArrayList<>();

            Menu menu = menuRepository.findById(inputDto.getMenuId()).orElseThrow(()
                    -> new IllegalArgumentException("존재하지 않는 메뉴 입니다. MENU ID : " + inputDto.getMenuId()));

            if ( inputDto.getOptions() != null ) {
                for ( OrderOptionInputDto optionInputDto : inputDto.getOptions() ) {
                    MenuOption menuOption = menuOptionRepository.findById(optionInputDto.getOptionId()).orElseThrow(()
                            -> new IllegalArgumentException("존재하지 않는 옵션 입니다. OPTION ID : " + optionInputDto.getOptionId()));

                    optionPriceSum += menuOption.getPrice();

                    menuOptions.add(menuOption);
                }
            }

            totalPrice = (menu.getPrice() + optionPriceSum) * inputDto.getQuantity();

            Order order = new Order(inputDto.getTableNumber(), inputDto.getQuantity(), menu.getName(), menu.getPrice(), totalPrice);
            Order savedOrder = orderRepository.save(order);

            List<OrderOptionDto> optionDtos = new ArrayList<>();

            if ( inputDto.getOptions() != null ) {
                for ( MenuOption menuOption : menuOptions ) {
                    OrderOption orderOption = new OrderOption(menuOption.getName(), menuOption.getPrice(), savedOrder);
                    orderOptionRepository.save(orderOption);

                    OrderOptionDto optionDto = new
                            OrderOptionDto(orderOption.getId(), orderOption.getName(), orderOption.getPrice());

                    optionDtos.add(optionDto);
                }
            }

            OrderDto orderDto
                    = new OrderDto(savedOrder.getId(), savedOrder.getTableNumber(), savedOrder.getQuantity(), savedOrder.getName(), savedOrder.getPrice(), savedOrder.getTotalPrice(), optionDtos);

            dtoList.add(orderDto);
        }

        return dtoList;
    }


    /**
     * 주문 전체 조회
     */
    public List<OrderDto> getAllOrders() {
        List<Order> orderList = orderRepository.findAllWithOptions();

        return orderList.stream().map( order -> {
            List<OrderOptionDto> optionDtoList = order.getOptions().stream()
                    .map( option ->
                            new OrderOptionDto(
                                    option.getId(),
                                    option.getName(),
                                    option.getPrice())).toList();

            return new OrderDto(
                    order.getId(),
                    order.getTableNumber(),
                    order.getQuantity(),
                    order.getName(),
                    order.getPrice(),
                    order.getTotalPrice(),
                    optionDtoList);
        }).toList();
    }

    public List<OrderDto> getOrderByTableNumber(int tableNumber) {
        return orderRepository.findByTableNumber(tableNumber).stream().map(this::convertDto).toList();
    }

    private OrderDto convertDto(Order order) {
        List<OrderOptionDto> optionDtos = order.getOptions().stream()
                .map(options -> new OrderOptionDto(options.getId(), options.getName(), options.getPrice()))
                .toList();

        return new OrderDto(order.getId(), order.getTableNumber(), order.getQuantity(), order.getName(), order.getPrice(), order.getTotalPrice(), optionDtos);
    }
}
