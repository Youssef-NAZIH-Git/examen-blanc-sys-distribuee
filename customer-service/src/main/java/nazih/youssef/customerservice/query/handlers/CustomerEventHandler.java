package nazih.youssef.customerservice.query.handlers;

import lombok.extern.slf4j.Slf4j;
import nazih.youssef.commonapi.events.CustomerCreatedEvent;
import nazih.youssef.commonapi.events.CustomerUpdatedEvent;
import nazih.youssef.customerservice.query.entities.Customer;
import nazih.youssef.customerservice.query.queries.WatchCustomerQuery;
import nazih.youssef.customerservice.query.repository.CustomerRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CustomerEventHandler {
    private final CustomerRepository customerRepository;
    private final QueryUpdateEmitter queryUpdateEmitter;

    public CustomerEventHandler(CustomerRepository customerRepository, QueryUpdateEmitter queryUpdateEmitter) {
        this.customerRepository = customerRepository;
        this.queryUpdateEmitter = queryUpdateEmitter;
    }

    @EventHandler
    public void on(CustomerCreatedEvent event, EventMessage<CustomerCreatedEvent> eventMessage) {
        log.info("Query Side CustomerCreatedEvent received");
        Customer customer = Customer.builder()
                .id(event.getCustomerId())
                .name(event.getName())
                .address(event.getAddress())
                .email(event.getEmail())
                .phone(event.getPhone())
                .createdAt(eventMessage.getTimestamp()) // date technique de l'evenement
                .build();
        customerRepository.save(customer);
    }

    @EventHandler
    public void on(CustomerUpdatedEvent event) {
        log.info("Query Side CustomerUpdatedEvent received");
        Customer customer = customerRepository.findById(event.getCustomerId()).get();
        customer.setName(event.getName());
        customer.setAddress(event.getAddress());
        customer.setEmail(event.getEmail());
        customer.setPhone(event.getPhone());
        Customer saved = customerRepository.save(customer);
        // pousse le client modifie vers les abonnes (suivi temps reel)
        queryUpdateEmitter.emit(WatchCustomerQuery.class,
                query -> query.getCustomerId().equals(event.getCustomerId()), saved);
    }
}
