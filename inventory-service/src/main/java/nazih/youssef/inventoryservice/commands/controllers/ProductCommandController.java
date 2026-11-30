package nazih.youssef.inventoryservice.commands.controllers;

import nazih.youssef.inventoryservice.commands.commands.AddProductCommand;
import nazih.youssef.inventoryservice.commands.commands.UpdateProductStatusCommand;
import nazih.youssef.inventoryservice.commands.commands.UpdateProductStockCommand;
import nazih.youssef.inventoryservice.commands.dto.AddProductRequestDTO;
import nazih.youssef.inventoryservice.commands.dto.UpdateProductStatusRequestDTO;
import nazih.youssef.inventoryservice.commands.dto.UpdateProductStockRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@RestController
@RequestMapping("/commands/product")
public class ProductCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public ProductCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/add")
    public CompletableFuture<String> addNewProduct(@RequestBody AddProductRequestDTO request) {
        return commandGateway.send(new AddProductCommand(
                UUID.randomUUID().toString(),
                request.name(),
                request.price(),
                request.quantity(),
                request.categoryId()));
    }

    @PutMapping("/updateStock")
    public CompletableFuture<String> updateStock(@RequestBody UpdateProductStockRequestDTO request) {
        return commandGateway.send(new UpdateProductStockCommand(
                request.productId(), request.quantity()));
    }

    @PutMapping("/updateStatus")
    public CompletableFuture<String> updateStatus(@RequestBody UpdateProductStatusRequestDTO request) {
        return commandGateway.send(new UpdateProductStatusCommand(
                request.productId(), request.status()));
    }

    // juste pour tester : lire tous les evenements d'un agregat dans l'event store
    @GetMapping("/events/{productId}")
    public Stream eventStore(@PathVariable String productId) {
        return eventStore.readEvents(productId).asStream();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> exceptionHandler(Exception exception) {
        return new ResponseEntity<>(exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
