package nazih.youssef.inventoryservice.query.handlers;

import lombok.extern.slf4j.Slf4j;
import nazih.youssef.commonapi.events.CategoryCreatedEvent;
import nazih.youssef.commonapi.events.ProductCreatedEvent;
import nazih.youssef.commonapi.events.ProductStatusUpdatedEvent;
import nazih.youssef.commonapi.events.ProductStockUpdatedEvent;
import nazih.youssef.inventoryservice.query.entities.Category;
import nazih.youssef.inventoryservice.query.entities.Product;
import nazih.youssef.inventoryservice.query.queries.WatchProductQuery;
import nazih.youssef.inventoryservice.query.repository.CategoryRepository;
import nazih.youssef.inventoryservice.query.repository.ProductRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class InventoryEventHandler {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final QueryUpdateEmitter queryUpdateEmitter;

    public InventoryEventHandler(CategoryRepository categoryRepository,
                                 ProductRepository productRepository,
                                 QueryUpdateEmitter queryUpdateEmitter) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.queryUpdateEmitter = queryUpdateEmitter;
    }

    @EventHandler
    public void on(CategoryCreatedEvent event) {
        log.info("Query Side CategoryCreatedEvent received");
        Category category = Category.builder()
                .id(event.getCategoryId())
                .name(event.getName())
                .description(event.getDescription())
                .build();
        categoryRepository.save(category);
    }

    @EventHandler
    public void on(ProductCreatedEvent event) {
        log.info("Query Side ProductCreatedEvent received");
        // null si la categorie n'existe pas
        Category category = categoryRepository.findById(event.getCategoryId()).orElse(null);
        Product product = Product.builder()
                .id(event.getProductId())
                .name(event.getName())
                .price(event.getPrice())
                .quantity(event.getQuantity())
                .status(event.getStatus())
                .category(category)
                .build();
        productRepository.save(product);
    }

    @EventHandler
    public void on(ProductStockUpdatedEvent event) {
        log.info("Query Side ProductStockUpdatedEvent received");
        Product product = productRepository.findById(event.getProductId()).get();
        product.setQuantity(event.getQuantity());
        emitUpdate(productRepository.save(product));
    }

    @EventHandler
    public void on(ProductStatusUpdatedEvent event) {
        log.info("Query Side ProductStatusUpdatedEvent received");
        Product product = productRepository.findById(event.getProductId()).get();
        product.setStatus(event.getStatus());
        emitUpdate(productRepository.save(product));
    }

    // pousse le produit modifie vers les abonnes (suivi temps reel)
    private void emitUpdate(Product product) {
        queryUpdateEmitter.emit(WatchProductQuery.class,
                query -> query.getProductId().equals(product.getId()), product);
    }
}
