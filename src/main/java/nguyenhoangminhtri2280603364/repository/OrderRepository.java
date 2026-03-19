package nguyenhoangminhtri2280603364.repository;

import nguyenhoangminhtri2280603364.model.Order;
import nguyenhoangminhtri2280603364.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user);

    // Get latest 5 orders for dashboard
    List<Order> findTop5ByOrderByOrderDateDesc();
}