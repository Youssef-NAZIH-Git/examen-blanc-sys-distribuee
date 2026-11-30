package nazih.youssef.orderservice.query.repository;

import nazih.youssef.orderservice.query.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, String> {
}
