package nazih.youssef.orderservice.query.repository;

import nazih.youssef.orderservice.query.entities.OrderLine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderLineRepository extends JpaRepository<OrderLine, String> {
    List<OrderLine> findByOrderId(String orderId);
}
