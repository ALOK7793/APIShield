
package com.apishield.service;

import com.apishield.entity.ApiOrder;
import com.apishield.entity.User;
import com.apishield.repository.ApiOrderRepository;
import com.apishield.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrderService {

    private final ApiOrderRepository orderRepository;
    private final UserRepository userRepository;

    public OrderService(
            ApiOrderRepository orderRepository,
            UserRepository userRepository) {

        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    // Create an order for the logged-in user
    @Transactional
    public ApiOrder createOrder(String email, String productName) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        ApiOrder order = new ApiOrder();

        order.setProductName(productName);
        order.setOwner(user);

        return orderRepository.save(order);
    }

    // Get only the logged-in user's orders
    @Transactional(readOnly = true)
    public List<ApiOrder> getMyOrders(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        return orderRepository.findByOwnerId(user.getId());
    }

    // Get a particular order only if it belongs to the logged-in user
    @Transactional(readOnly = true)
    public ApiOrder getMyOrder(Long orderId, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        return orderRepository
                .findByIdAndOwnerId(orderId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));
    }
}
