package nazih.youssef.orderservice.query.repository;

import nazih.youssef.orderservice.query.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, String> {
}
