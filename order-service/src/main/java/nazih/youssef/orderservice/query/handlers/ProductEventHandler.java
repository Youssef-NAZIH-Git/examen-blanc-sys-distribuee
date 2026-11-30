package nazih.youssef.orderservice.query.handlers;

import lombok.extern.slf4j.Slf4j;
import nazih.youssef.commonapi.events.ProductCreatedEvent;
import nazih.youssef.orderservice.query.entities.Product;
import nazih.youssef.orderservice.query.repository.ProductRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ProductEventHandler {
    private final ProductRepository productRepository;

    public ProductEventHandler(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @EventHandler
    public void on(ProductCreatedEvent event) {
        log.info("Query Side ProductCreatedEvent received");
        Product product = Product.builder()
                .id(event.getProductId())
                .name(event.getName())
                .price(event.getPrice())
                .build();
        productRepository.save(product);
    }
}
