package nazih.youssef.inventoryservice.commands.aggregates;

import lombok.extern.slf4j.Slf4j;
import nazih.youssef.commonapi.enums.ProductStatus;
import nazih.youssef.commonapi.events.ProductCreatedEvent;
import nazih.youssef.commonapi.events.ProductStatusUpdatedEvent;
import nazih.youssef.commonapi.events.ProductStockUpdatedEvent;
import nazih.youssef.inventoryservice.commands.commands.AddProductCommand;
import nazih.youssef.inventoryservice.commands.commands.UpdateProductStatusCommand;
import nazih.youssef.inventoryservice.commands.commands.UpdateProductStockCommand;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@Slf4j
public class ProductAggregate {
    @AggregateIdentifier
    private String productId;
    private String name;
    private double price;
    private int quantity;
    private ProductStatus status;
    private String categoryId;

    public ProductAggregate() {
        // obligatoire pour Axon
    }

    // fonctions de decision
    @CommandHandler
    public ProductAggregate(AddProductCommand command) {
        log.info("AddProductCommand received");
        if (command.getName() == null || command.getName().isBlank())
            throw new IllegalArgumentException("Product name is required");
        if (command.getCategoryId() == null || command.getCategoryId().isBlank())
            throw new IllegalArgumentException("Product category is required");
        if (command.getPrice() <= 0)
            throw new IllegalArgumentException("Price must be positive");
        if (command.getQuantity() < 0)
            throw new IllegalArgumentException("Quantity must not be negative");
        AggregateLifecycle.apply(new ProductCreatedEvent(
                command.getId(),
                command.getName(),
                command.getPrice(),
                command.getQuantity(),
                command.getQuantity() > 0 ? ProductStatus.AVAILABLE : ProductStatus.OUT_OF_STOCK,
                command.getCategoryId()));
    }

    @CommandHandler
    public void handle(UpdateProductStockCommand command) {
        log.info("UpdateProductStockCommand received");
        if (command.getQuantity() < 0)
            throw new IllegalArgumentException("Quantity must not be negative");
        AggregateLifecycle.apply(new ProductStockUpdatedEvent(
                command.getId(), command.getQuantity()));
        // une commande peut produire plusieurs evenements : le statut suit le stock
        if (command.getQuantity() == 0 && status == ProductStatus.AVAILABLE)
            AggregateLifecycle.apply(new ProductStatusUpdatedEvent(
                    command.getId(), ProductStatus.OUT_OF_STOCK));
        else if (command.getQuantity() > 0 && status == ProductStatus.OUT_OF_STOCK)
            AggregateLifecycle.apply(new ProductStatusUpdatedEvent(
                    command.getId(), ProductStatus.AVAILABLE));
    }

    @CommandHandler
    public void handle(UpdateProductStatusCommand command) {
        log.info("UpdateProductStatusCommand received");
        if (command.getStatus() == null)
            throw new IllegalArgumentException("Product status is required");
        if (command.getStatus() == status)
            throw new RuntimeException("This product is already in " + command.getStatus() + " status");
        AggregateLifecycle.apply(new ProductStatusUpdatedEvent(
                command.getId(), command.getStatus()));
    }

    // fonctions d'evolution
    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        log.info("ProductCreatedEvent occurred");
        this.productId = event.getProductId();
        this.name = event.getName();
        this.price = event.getPrice();
        this.quantity = event.getQuantity();
        this.status = event.getStatus();
        this.categoryId = event.getCategoryId();
    }

    @EventSourcingHandler
    public void on(ProductStockUpdatedEvent event) {
        log.info("ProductStockUpdatedEvent occurred");
        this.productId = event.getProductId();
        this.quantity = event.getQuantity();
    }

    @EventSourcingHandler
    public void on(ProductStatusUpdatedEvent event) {
        log.info("ProductStatusUpdatedEvent occurred");
        this.productId = event.getProductId();
        this.status = event.getStatus();
    }
}
