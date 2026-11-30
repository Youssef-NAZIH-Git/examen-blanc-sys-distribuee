package nazih.youssef.orderservice.commands.controllers;

import nazih.youssef.orderservice.commands.commands.AddOrderLineCommand;
import nazih.youssef.orderservice.commands.commands.CreateOrderCommand;
import nazih.youssef.orderservice.commands.commands.UpdateOrderStatusCommand;
import nazih.youssef.orderservice.commands.dto.AddOrderLineRequestDTO;
import nazih.youssef.orderservice.commands.dto.CreateOrderRequestDTO;
import nazih.youssef.orderservice.commands.dto.UpdateOrderStatusRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@RestController
@RequestMapping("/commands/order")
public class OrderCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public OrderCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/create")
    public CompletableFuture<String> createOrder(@RequestBody CreateOrderRequestDTO request) {
        return commandGateway.send(new CreateOrderCommand(
                UUID.randomUUID().toString(),
                request.customerId(),
                request.deliveryAddress()));
    }

    @PostMapping("/addLine")
    public CompletableFuture<String> addOrderLine(@RequestBody AddOrderLineRequestDTO request) {
        return commandGateway.send(new AddOrderLineCommand(
                request.orderId(),
                UUID.randomUUID().toString(),
                request.productId(),
                request.quantity(),
                request.unitPrice(),
                request.discount()));
    }

    @PutMapping("/updateStatus")
    public CompletableFuture<String> updateStatus(@RequestBody UpdateOrderStatusRequestDTO request) {
        return commandGateway.send(new UpdateOrderStatusCommand(
                request.orderId(), request.status()));
    }

    // juste pour tester : lire tous les evenements d'un agregat dans l'event store
    @GetMapping("/events/{orderId}")
    public Stream eventStore(@PathVariable String orderId) {
        return eventStore.readEvents(orderId).asStream();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> exceptionHandler(Exception exception) {
        return new ResponseEntity<>(exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
