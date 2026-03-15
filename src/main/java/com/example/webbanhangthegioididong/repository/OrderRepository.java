package com.example.webbanhangthegioididong.repository;

import com.example.webbanhangthegioididong.model.Order;
import com.example.webbanhangthegioididong.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user);

    // Get latest 5 orders for dashboard
    List<Order> findTop5ByOrderByOrderDateDesc();
}