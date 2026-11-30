package nazih.youssef.orderservice.query.repository;

import nazih.youssef.orderservice.query.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, String> {
}
