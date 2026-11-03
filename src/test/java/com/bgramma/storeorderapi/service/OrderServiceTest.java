package com.bgramma.storeorderapi.service;

import com.bgramma.storeorderapi.dto.OrderInputDto;
import com.bgramma.storeorderapi.dto.OrderOptionInputDto;
import com.bgramma.storeorderapi.entity.Menu;
import com.bgramma.storeorderapi.entity.MenuOption;
import com.bgramma.storeorderapi.entity.Order;
import com.bgramma.storeorderapi.entity.OrderOption;
import com.bgramma.storeorderapi.repository.MenuOptionRepository;
import com.bgramma.storeorderapi.repository.MenuRepository;
import com.bgramma.storeorderapi.repository.OrderOptionRepository;
import com.bgramma.storeorderapi.repository.OrderRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @InjectMocks
    private OrderService orderService;

    // Mock 클래스
    @Mock
    private MenuRepository menuRepository;
    @Mock
    private MenuOptionRepository menuOptionRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private OrderOptionRepository orderOptionRepository;

    @Captor
    private ArgumentCaptor<Order> orderCaptor;
    @Captor
    private ArgumentCaptor<OrderOption> optionCaptor;

    @Test
    @DisplayName("주문하면 DB의 원본 이름과 가격이 저장된다.")
    void inputOrder_savesDBSnapshot() {

        Menu menu = new Menu("아메리카노", 4000);
        MenuOption menuOption = new MenuOption("샷 추가", 500);

        given(menuRepository.findById(1L)).willReturn(Optional.of(menu));
        given(menuOptionRepository.findById(1L)).willReturn(Optional.of(menuOption));
        given(orderRepository.save(any(Order.class))).willAnswer(invocation ->
                invocation.getArgument(0)
        );

        OrderOptionInputDto optionInputDto = new OrderOptionInputDto();
        ReflectionTestUtils.setField(optionInputDto, "optionId", 1L);

        OrderInputDto request = new OrderInputDto();
        ReflectionTestUtils.setField(request, "menuId", 1L);
        ReflectionTestUtils.setField(request, "tableNumber", 2);
        ReflectionTestUtils.setField(request, "quantity", 3);
        ReflectionTestUtils.setField(request, "options", List.of(optionInputDto));

        orderService.inputOrder(List.of(request));

        verify(orderRepository).save(orderCaptor.capture());
        verify(orderOptionRepository).save(optionCaptor.capture());

        Order savedOrder = orderCaptor.getValue();
        OrderOption savedOption = optionCaptor.getValue();

        assertEquals("아메리카노", savedOrder.getName());
        assertEquals(4000, savedOrder.getPrice());
        assertEquals("샷 추가", savedOption.getName());
        assertEquals(500, savedOption.getPrice());

    }

    @Test
    @DisplayName("존재하지 않는 메뉴로 주문하면 예외가 발생.")
    void inputOrder_menuNotFound() {
        given(menuRepository.findById(99L)).willReturn(Optional.empty());

        OrderOptionInputDto optionInputDto = new OrderOptionInputDto();
        ReflectionTestUtils.setField(optionInputDto, "optionId", 1L);

        OrderInputDto request = new OrderInputDto();
        ReflectionTestUtils.setField(request, "menuId", 99L);
        ReflectionTestUtils.setField(request, "tableNumber", 2);
        ReflectionTestUtils.setField(request, "quantity", 3);
        ReflectionTestUtils.setField(request, "options", List.of(optionInputDto));

        assertThrows(IllegalArgumentException.class, () -> orderService.inputOrder(List.of(request)));
    }

}
