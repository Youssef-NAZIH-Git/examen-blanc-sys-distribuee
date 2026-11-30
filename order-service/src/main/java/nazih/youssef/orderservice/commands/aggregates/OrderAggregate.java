package nazih.youssef.orderservice.commands.aggregates;

import lombok.extern.slf4j.Slf4j;
import nazih.youssef.commonapi.enums.OrderStatus;
import nazih.youssef.commonapi.events.OrderCreatedEvent;
import nazih.youssef.commonapi.events.OrderLineAddedEvent;
import nazih.youssef.commonapi.events.OrderStatusUpdatedEvent;
import nazih.youssef.orderservice.commands.commands.AddOrderLineCommand;
import nazih.youssef.orderservice.commands.commands.CreateOrderCommand;
import nazih.youssef.orderservice.commands.commands.UpdateOrderStatusCommand;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.ArrayList;
import java.util.List;

@Aggregate
@Slf4j
public class OrderAggregate {
    @AggregateIdentifier
    private String orderId;
    private String customerId;
    private String deliveryAddress;
    private OrderStatus status;
    private List<String> orderLineIds = new ArrayList<>();

    public OrderAggregate() {
        // obligatoire pour Axon
    }

    // fonctions de decision
    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {
        log.info("CreateOrderCommand received");
        if (command.getCustomerId() == null || command.getCustomerId().isBlank())
            throw new IllegalArgumentException("Order customer is required");
        if (command.getDeliveryAddress() == null || command.getDeliveryAddress().isBlank())
            throw new IllegalArgumentException("Delivery address is required");
        AggregateLifecycle.apply(new OrderCreatedEvent(
                command.getId(),
                command.getCustomerId(),
                command.getDeliveryAddress(),
                OrderStatus.CREATED));
    }

    @CommandHandler
    public void handle(AddOrderLineCommand command) {
        log.info("AddOrderLineCommand received");
        if (status != OrderStatus.CREATED)
            throw new RuntimeException("Lines can not be added to an order in " + status + " status");
        if (command.getProductId() == null || command.getProductId().isBlank())
            throw new IllegalArgumentException("Product is required");
        if (command.getQuantity() <= 0)
            throw new IllegalArgumentException("Quantity must be positive");
        if (command.getUnitPrice() <= 0)
            throw new IllegalArgumentException("Unit price must be positive");
        if (command.getDiscount() < 0 || command.getDiscount() > 100)
            throw new IllegalArgumentException("Discount must be between 0 and 100");
        AggregateLifecycle.apply(new OrderLineAddedEvent(
                command.getId(),
                command.getOrderLineId(),
                command.getProductId(),
                command.getQuantity(),
                command.getUnitPrice(),
                command.getDiscount()));
    }

    @CommandHandler
    public void handle(UpdateOrderStatusCommand command) {
        log.info("UpdateOrderStatusCommand received");
        if (command.getStatus() == null)
            throw new IllegalArgumentException("Order status is required");
        if (command.getStatus() == status)
            throw new RuntimeException("This order is already in " + command.getStatus() + " status");
        if (!isAllowed(command.getStatus()))
            throw new RuntimeException("An order can not go from " + status + " to " + command.getStatus());
        if (command.getStatus() == OrderStatus.ACTIVATED && orderLineIds.isEmpty())
            throw new RuntimeException("An order without lines can not be activated");
        AggregateLifecycle.apply(new OrderStatusUpdatedEvent(
                command.getId(), command.getStatus()));
    }

    private boolean isAllowed(OrderStatus newStatus) {
        return switch (status) {
            case CREATED -> newStatus == OrderStatus.ACTIVATED || newStatus == OrderStatus.ABANDONED;
            case ACTIVATED -> newStatus == OrderStatus.IN_PREPARATION || newStatus == OrderStatus.ABANDONED;
            case IN_PREPARATION -> newStatus == OrderStatus.SHIPPED;
            case SHIPPED -> newStatus == OrderStatus.DELIVERED;
            case DELIVERED, ABANDONED -> false;
        };
    }

    // fonctions d'evolution
    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        log.info("OrderCreatedEvent occurred");
        this.orderId = event.getOrderId();
        this.customerId = event.getCustomerId();
        this.deliveryAddress = event.getDeliveryAddress();
        this.status = event.getStatus();
    }

    @EventSourcingHandler
    public void on(OrderLineAddedEvent event) {
        log.info("OrderLineAddedEvent occurred");
        this.orderId = event.getOrderId();
        this.orderLineIds.add(event.getOrderLineId());
    }

    @EventSourcingHandler
    public void on(OrderStatusUpdatedEvent event) {
        log.info("OrderStatusUpdatedEvent occurred");
        this.orderId = event.getOrderId();
        this.status = event.getStatus();
    }
}
