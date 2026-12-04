
package com.apishield.repository;

import com.apishield.entity.ApiOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApiOrderRepository extends JpaRepository<ApiOrder, Long> {

    List<ApiOrder> findByOwnerId(Long ownerId);

    Optional<ApiOrder> findByIdAndOwnerId(Long orderId, Long ownerId);
}
