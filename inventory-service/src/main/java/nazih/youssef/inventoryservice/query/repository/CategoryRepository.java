package nazih.youssef.inventoryservice.query.repository;

import nazih.youssef.inventoryservice.query.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, String> {
}
