package nazih.youssef.orderservice.query.handlers;

import lombok.extern.slf4j.Slf4j;
import nazih.youssef.commonapi.enums.OrderStatus;
import nazih.youssef.commonapi.events.OrderCreatedEvent;
import nazih.youssef.commonapi.events.OrderEvent;
import nazih.youssef.commonapi.events.OrderLineAddedEvent;
import nazih.youssef.commonapi.events.OrderStatusUpdatedEvent;
import nazih.youssef.orderservice.query.entities.Order;
import nazih.youssef.orderservice.query.entities.OrderLine;
import nazih.youssef.orderservice.query.queries.WatchOrderQuery;
import nazih.youssef.orderservice.query.repository.OrderLineRepository;
import nazih.youssef.orderservice.query.repository.OrderRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
@Slf4j
public class OrderEventHandler {
    private final OrderRepository orderRepository;
    private final OrderLineRepository orderLineRepository;
    private final QueryUpdateEmitter queryUpdateEmitter;
    private final StreamBridge streamBridge;

    public OrderEventHandler(OrderRepository orderRepository,
                             OrderLineRepository orderLineRepository,
                             QueryUpdateEmitter queryUpdateEmitter,
                             StreamBridge streamBridge) {
        this.orderRepository = orderRepository;
        this.orderLineRepository = orderLineRepository;
        this.queryUpdateEmitter = queryUpdateEmitter;
        this.streamBridge = streamBridge;
    }

    @EventHandler
    public void on(OrderCreatedEvent event, EventMessage<OrderCreatedEvent> eventMessage) {
        log.info("Query Side OrderCreatedEvent received");
        Order order = Order.builder()
                .id(event.getOrderId())
                .orderDate(eventMessage.getTimestamp()) // date technique de l'evenement
                .deliveryAddress(event.getDeliveryAddress())
                .status(event.getStatus())
                .customerId(event.getCustomerId())
                .build();
        orderRepository.save(order);
    }

    @EventHandler
    public void on(OrderLineAddedEvent event) {
        log.info("Query Side OrderLineAddedEvent received");
        Order order = orderRepository.findById(event.getOrderId()).get();
        OrderLine orderLine = OrderLine.builder()
                .id(event.getOrderLineId())
                .quantity(event.getQuantity())
                .unitPrice(event.getUnitPrice())
                .discount(event.getDiscount())
                .productId(event.getProductId())
                .order(order)
                .build();
        orderLineRepository.save(orderLine);
        order.setTotal(order.getTotal()
                + event.getQuantity() * event.getUnitPrice() * (1 - event.getDiscount() / 100));
        emitUpdate(orderRepository.save(order));
    }

    @EventHandler
    public void on(OrderStatusUpdatedEvent event, EventMessage<OrderStatusUpdatedEvent> eventMessage) {
        log.info("Query Side OrderStatusUpdatedEvent received");
        Order order = orderRepository.findById(event.getOrderId()).get();
        order.setStatus(event.getStatus());
        if (event.getStatus() == OrderStatus.DELIVERED)
            order.setDeliveryDate(eventMessage.getTimestamp());
        emitUpdate(orderRepository.save(order));
        // une commande activee est publiee dans kafka pour analytics-service
        if (event.getStatus() == OrderStatus.ACTIVATED)
            streamBridge.send("ORDERS", new OrderEvent(order.getId(), order.getCustomerId(),
                    order.getTotal(), Date.from(eventMessage.getTimestamp())));
    }

    // pousse la commande modifiee vers les abonnes (suivi temps reel)
    private void emitUpdate(Order order) {
        queryUpdateEmitter.emit(WatchOrderQuery.class,
                query -> query.getOrderId().equals(order.getId()), order);
    }
}
