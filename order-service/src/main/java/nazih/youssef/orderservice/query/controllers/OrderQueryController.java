package nazih.youssef.orderservice.query.controllers;

import nazih.youssef.orderservice.query.dto.OrderDetailsResponseDTO;
import nazih.youssef.orderservice.query.entities.Order;
import nazih.youssef.orderservice.query.queries.GetAllOrdersQuery;
import nazih.youssef.orderservice.query.queries.GetOrderDetailsQuery;
import nazih.youssef.orderservice.query.queries.WatchOrderQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.queryhandling.SubscriptionQueryResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/query/order")
public class OrderQueryController {
    private final QueryGateway queryGateway;

    public OrderQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<Order>> getAllOrders() {
        return queryGateway.query(new GetAllOrdersQuery(),
                ResponseTypes.multipleInstancesOf(Order.class));
    }

    @GetMapping("/{orderId}")
    public CompletableFuture<OrderDetailsResponseDTO> getOrderDetails(@PathVariable String orderId) {
        return queryGateway.query(new GetOrderDetailsQuery(orderId),
                ResponseTypes.instanceOf(OrderDetailsResponseDTO.class));
    }

    // suivi temps reel en Server-Sent Events
    @GetMapping(value = "/watch/{orderId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Order> watch(@PathVariable String orderId) {
        SubscriptionQueryResult<Order, Order> result =
                queryGateway.subscriptionQuery(new WatchOrderQuery(orderId),
                        ResponseTypes.instanceOf(Order.class),
                        ResponseTypes.instanceOf(Order.class));
        return result.initialResult().concatWith(result.updates());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> exceptionHandler(Exception exception) {
        return new ResponseEntity<>(exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
