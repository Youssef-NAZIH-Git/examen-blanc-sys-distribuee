package nazih.youssef.inventoryservice.query.controllers;

import nazih.youssef.inventoryservice.query.entities.Product;
import nazih.youssef.inventoryservice.query.queries.GetAllProductsQuery;
import nazih.youssef.inventoryservice.query.queries.GetProductQuery;
import nazih.youssef.inventoryservice.query.queries.WatchProductQuery;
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
@RequestMapping("/query/product")
public class ProductQueryController {
    private final QueryGateway queryGateway;

    public ProductQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<Product>> getAllProducts() {
        return queryGateway.query(new GetAllProductsQuery(),
                ResponseTypes.multipleInstancesOf(Product.class));
    }

    @GetMapping("/{productId}")
    public CompletableFuture<Product> getProduct(@PathVariable String productId) {
        return queryGateway.query(new GetProductQuery(productId),
                ResponseTypes.instanceOf(Product.class));
    }

    // suivi temps reel en Server-Sent Events
    @GetMapping(value = "/watch/{productId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Product> watch(@PathVariable String productId) {
        SubscriptionQueryResult<Product, Product> result =
                queryGateway.subscriptionQuery(new WatchProductQuery(productId),
                        ResponseTypes.instanceOf(Product.class),
                        ResponseTypes.instanceOf(Product.class));
        return result.initialResult().concatWith(result.updates());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> exceptionHandler(Exception exception) {
        return new ResponseEntity<>(exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
