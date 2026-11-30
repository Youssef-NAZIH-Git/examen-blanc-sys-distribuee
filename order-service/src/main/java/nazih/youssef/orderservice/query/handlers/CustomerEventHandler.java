package nazih.youssef.orderservice.query.handlers;

import lombok.extern.slf4j.Slf4j;
import nazih.youssef.commonapi.events.CustomerCreatedEvent;
import nazih.youssef.commonapi.events.CustomerUpdatedEvent;
import nazih.youssef.orderservice.query.entities.Customer;
import nazih.youssef.orderservice.query.repository.CustomerRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CustomerEventHandler {
    private final CustomerRepository customerRepository;

    public CustomerEventHandler(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @EventHandler
    public void on(CustomerCreatedEvent event) {
        log.info("Query Side CustomerCreatedEvent received");
        Customer customer = Customer.builder()
                .id(event.getCustomerId())
                .name(event.getName())
                .email(event.getEmail())
                .build();
        customerRepository.save(customer);
    }

    @EventHandler
    public void on(CustomerUpdatedEvent event) {
        log.info("Query Side CustomerUpdatedEvent received");
        Customer customer = customerRepository.findById(event.getCustomerId()).get();
        customer.setName(event.getName());
        customer.setEmail(event.getEmail());
        customerRepository.save(customer);
    }
}
