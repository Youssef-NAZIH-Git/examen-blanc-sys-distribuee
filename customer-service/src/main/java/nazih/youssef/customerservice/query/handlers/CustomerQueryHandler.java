package nazih.youssef.customerservice.query.handlers;

import nazih.youssef.customerservice.query.entities.Customer;
import nazih.youssef.customerservice.query.queries.GetAllCustomersQuery;
import nazih.youssef.customerservice.query.queries.GetCustomerQuery;
import nazih.youssef.customerservice.query.queries.WatchCustomerQuery;
import nazih.youssef.customerservice.query.repository.CustomerRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CustomerQueryHandler {
    private final CustomerRepository customerRepository;

    public CustomerQueryHandler(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @QueryHandler
    public List<Customer> on(GetAllCustomersQuery query) {
        return customerRepository.findAll();
    }

    @QueryHandler
    public Customer on(GetCustomerQuery query) {
        return customerRepository.findById(query.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));
    }

    @QueryHandler
    public Customer on(WatchCustomerQuery query) {
        // resultat initial de la subscription query
        return customerRepository.findById(query.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));
    }
}
