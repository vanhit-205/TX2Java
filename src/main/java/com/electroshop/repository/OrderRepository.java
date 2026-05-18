package com.electroshop.repository;

import com.electroshop.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {"user", "items", "items.product"})
    Page<Order> findByUserEmail(String email, Pageable pageable);

    @EntityGraph(attributePaths = {"user", "items", "items.product"})
    Page<Order> findAll(Pageable pageable);
}
