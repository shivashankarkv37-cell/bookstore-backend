package com.booknest.booknest_backend.repository;

import com.booknest.booknest_backend.entity.Orders;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrdersRepository extends JpaRepository<Orders, Long> {

    List<Orders> findByUserIdOrderByOrderDateDesc(Long userId);

    Optional<Orders> findByIdAndUserId(Long id, Long userId);
}