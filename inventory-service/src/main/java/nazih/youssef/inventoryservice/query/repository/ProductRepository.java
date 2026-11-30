package nazih.youssef.inventoryservice.query.repository;

import nazih.youssef.inventoryservice.query.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, String> {
}
