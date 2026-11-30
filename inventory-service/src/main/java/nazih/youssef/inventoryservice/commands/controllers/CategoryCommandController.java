package nazih.youssef.inventoryservice.commands.controllers;

import nazih.youssef.inventoryservice.commands.commands.AddCategoryCommand;
import nazih.youssef.inventoryservice.commands.dto.AddCategoryRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@RestController
@RequestMapping("/commands/category")
public class CategoryCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public CategoryCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/add")
    public CompletableFuture<String> addNewCategory(@RequestBody AddCategoryRequestDTO request) {
        return commandGateway.send(new AddCategoryCommand(
                UUID.randomUUID().toString(),
                request.name(),
                request.description()));
    }

    // juste pour tester : lire tous les evenements d'un agregat dans l'event store
    @GetMapping("/events/{categoryId}")
    public Stream eventStore(@PathVariable String categoryId) {
        return eventStore.readEvents(categoryId).asStream();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> exceptionHandler(Exception exception) {
        return new ResponseEntity<>(exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
