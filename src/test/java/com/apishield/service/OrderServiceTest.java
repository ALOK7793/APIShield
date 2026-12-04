package com.apishield.service;

import com.apishield.entity.ApiOrder;
import com.apishield.entity.User;
import com.apishield.repository.ApiOrderRepository;
import com.apishield.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private ApiOrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void userCannotAccessAnotherUsersOrder() {

        // Rahul's user account
        User rahul = mock(User.class);

        when(rahul.getId()).thenReturn(2L);

        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(rahul));

        // Rahul tries to access Alok's order (ID 1)
        when(orderRepository.findByIdAndOwnerId(1L, 2L))
                .thenReturn(Optional.empty());

        // The service should throw 404
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.getMyOrder(1L, "rahul@gmail.com")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(orderRepository).findByIdAndOwnerId(1L, 2L);
    }

    @Test
    void userCanAccessTheirOwnOrder() {

        User alok = mock(User.class);

        when(alok.getId()).thenReturn(1L);

        when(userRepository.findByEmail("alok@gmail.com"))
                .thenReturn(Optional.of(alok));

        ApiOrder order = mock(ApiOrder.class);

        when(orderRepository.findByIdAndOwnerId(1L, 1L))
                .thenReturn(Optional.of(order));

        ApiOrder result =
                orderService.getMyOrder(1L, "alok@gmail.com");

        assertNotNull(result);

        verify(orderRepository).findByIdAndOwnerId(1L, 1L);
    }
}