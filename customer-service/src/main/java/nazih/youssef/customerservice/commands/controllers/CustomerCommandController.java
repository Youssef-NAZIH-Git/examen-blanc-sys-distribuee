package nazih.youssef.customerservice.commands.controllers;

import nazih.youssef.customerservice.commands.commands.AddCustomerCommand;
import nazih.youssef.customerservice.commands.commands.UpdateCustomerCommand;
import nazih.youssef.customerservice.commands.dto.AddCustomerRequestDTO;
import nazih.youssef.customerservice.commands.dto.UpdateCustomerRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@RestController
@RequestMapping("/commands/customer")
public class CustomerCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public CustomerCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/add")
    public CompletableFuture<String> addNewCustomer(@RequestBody AddCustomerRequestDTO request) {
        return commandGateway.send(new AddCustomerCommand(
                UUID.randomUUID().toString(),
                request.name(),
                request.address(),
                request.email(),
                request.phone()));
    }

    @PutMapping("/update")
    public CompletableFuture<String> updateCustomer(@RequestBody UpdateCustomerRequestDTO request) {
        return commandGateway.send(new UpdateCustomerCommand(
                request.customerId(),
                request.name(),
                request.address(),
                request.email(),
                request.phone()));
    }

    // juste pour tester : lire tous les evenements d'un agregat dans l'event store
    @GetMapping("/events/{customerId}")
    public Stream eventStore(@PathVariable String customerId) {
        return eventStore.readEvents(customerId).asStream();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> exceptionHandler(Exception exception) {
        return new ResponseEntity<>(exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
