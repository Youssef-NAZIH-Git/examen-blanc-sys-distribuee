package nazih.youssef.customerservice.query.controllers;

import nazih.youssef.customerservice.query.entities.Customer;
import nazih.youssef.customerservice.query.queries.GetAllCustomersQuery;
import nazih.youssef.customerservice.query.queries.GetCustomerQuery;
import nazih.youssef.customerservice.query.queries.WatchCustomerQuery;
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
@RequestMapping("/query/customer")
public class CustomerQueryController {
    private final QueryGateway queryGateway;

    public CustomerQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<Customer>> getAllCustomers() {
        return queryGateway.query(new GetAllCustomersQuery(),
                ResponseTypes.multipleInstancesOf(Customer.class));
    }

    @GetMapping("/{customerId}")
    public CompletableFuture<Customer> getCustomer(@PathVariable String customerId) {
        return queryGateway.query(new GetCustomerQuery(customerId),
                ResponseTypes.instanceOf(Customer.class));
    }

    // suivi temps reel en Server-Sent Events
    @GetMapping(value = "/watch/{customerId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Customer> watch(@PathVariable String customerId) {
        SubscriptionQueryResult<Customer, Customer> result =
                queryGateway.subscriptionQuery(new WatchCustomerQuery(customerId),
                        ResponseTypes.instanceOf(Customer.class),
                        ResponseTypes.instanceOf(Customer.class));
        return result.initialResult().concatWith(result.updates());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> exceptionHandler(Exception exception) {
        return new ResponseEntity<>(exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
