package nazih.youssef.customerservice.commands.aggregates;

import lombok.extern.slf4j.Slf4j;
import nazih.youssef.commonapi.events.CustomerCreatedEvent;
import nazih.youssef.commonapi.events.CustomerUpdatedEvent;
import nazih.youssef.customerservice.commands.commands.AddCustomerCommand;
import nazih.youssef.customerservice.commands.commands.UpdateCustomerCommand;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@Slf4j
public class CustomerAggregate {
    @AggregateIdentifier
    private String customerId;
    private String name;
    private String address;
    private String email;
    private String phone;

    public CustomerAggregate() {
        // obligatoire pour Axon
    }

    // fonctions de decision
    @CommandHandler
    public CustomerAggregate(AddCustomerCommand command) {
        log.info("AddCustomerCommand received");
        checkNameAndEmail(command.getName(), command.getEmail());
        AggregateLifecycle.apply(new CustomerCreatedEvent(
                command.getId(),
                command.getName(),
                command.getAddress(),
                command.getEmail(),
                command.getPhone()));
    }

    @CommandHandler
    public void handle(UpdateCustomerCommand command) {
        log.info("UpdateCustomerCommand received");
        checkNameAndEmail(command.getName(), command.getEmail());
        AggregateLifecycle.apply(new CustomerUpdatedEvent(
                command.getId(),
                command.getName(),
                command.getAddress(),
                command.getEmail(),
                command.getPhone()));
    }

    private void checkNameAndEmail(String name, String email) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Customer name is required");
        if (email == null || email.isBlank())
            throw new IllegalArgumentException("Customer email is required");
    }

    // fonctions d'evolution
    @EventSourcingHandler
    public void on(CustomerCreatedEvent event) {
        log.info("CustomerCreatedEvent occurred");
        this.customerId = event.getCustomerId();
        this.name = event.getName();
        this.address = event.getAddress();
        this.email = event.getEmail();
        this.phone = event.getPhone();
    }

    @EventSourcingHandler
    public void on(CustomerUpdatedEvent event) {
        log.info("CustomerUpdatedEvent occurred");
        this.customerId = event.getCustomerId();
        this.name = event.getName();
        this.address = event.getAddress();
        this.email = event.getEmail();
        this.phone = event.getPhone();
    }
}
