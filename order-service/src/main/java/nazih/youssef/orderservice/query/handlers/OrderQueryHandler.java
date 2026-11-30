package nazih.youssef.orderservice.query.handlers;

import nazih.youssef.orderservice.query.dto.OrderDetailsResponseDTO;
import nazih.youssef.orderservice.query.dto.OrderLineResponseDTO;
import nazih.youssef.orderservice.query.entities.Customer;
import nazih.youssef.orderservice.query.entities.Order;
import nazih.youssef.orderservice.query.entities.OrderLine;
import nazih.youssef.orderservice.query.entities.Product;
import nazih.youssef.orderservice.query.queries.GetAllOrdersQuery;
import nazih.youssef.orderservice.query.queries.GetOrderDetailsQuery;
import nazih.youssef.orderservice.query.queries.WatchOrderQuery;
import nazih.youssef.orderservice.query.repository.CustomerRepository;
import nazih.youssef.orderservice.query.repository.OrderLineRepository;
import nazih.youssef.orderservice.query.repository.OrderRepository;
import nazih.youssef.orderservice.query.repository.ProductRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class OrderQueryHandler {
    private final OrderRepository orderRepository;
    private final OrderLineRepository orderLineRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public OrderQueryHandler(OrderRepository orderRepository, OrderLineRepository orderLineRepository,
                             CustomerRepository customerRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.orderLineRepository = orderLineRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    @QueryHandler
    public List<Order> on(GetAllOrdersQuery query) {
        return orderRepository.findAll();
    }

    @QueryHandler
    public OrderDetailsResponseDTO on(GetOrderDetailsQuery query) {
        Order order = findOrder(query.getOrderId());
        // null si le client n'existe pas
        Customer customer = customerRepository.findById(order.getCustomerId()).orElse(null);
        List<OrderLineResponseDTO> lines = new ArrayList<>();
        for (OrderLine line : orderLineRepository.findByOrderId(order.getId())) {
            String productName = productRepository.findById(line.getProductId())
                    .map(Product::getName).orElse(null);
            lines.add(new OrderLineResponseDTO(line.getId(), line.getProductId(), productName,
                    line.getQuantity(), line.getUnitPrice(), line.getDiscount()));
        }
        return new OrderDetailsResponseDTO(order, customer, lines);
    }

    @QueryHandler
    public Order on(WatchOrderQuery query) {
        // resultat initial de la subscription query
        return findOrder(query.getOrderId());
    }

    private Order findOrder(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }
}
