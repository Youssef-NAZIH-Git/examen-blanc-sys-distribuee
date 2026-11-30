package nazih.youssef.inventoryservice.query.handlers;

import nazih.youssef.inventoryservice.query.entities.Category;
import nazih.youssef.inventoryservice.query.entities.Product;
import nazih.youssef.inventoryservice.query.queries.GetAllCategoriesQuery;
import nazih.youssef.inventoryservice.query.queries.GetAllProductsQuery;
import nazih.youssef.inventoryservice.query.queries.GetProductQuery;
import nazih.youssef.inventoryservice.query.queries.WatchProductQuery;
import nazih.youssef.inventoryservice.query.repository.CategoryRepository;
import nazih.youssef.inventoryservice.query.repository.ProductRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InventoryQueryHandler {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public InventoryQueryHandler(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @QueryHandler
    public List<Category> on(GetAllCategoriesQuery query) {
        return categoryRepository.findAll();
    }

    @QueryHandler
    public List<Product> on(GetAllProductsQuery query) {
        return productRepository.findAll();
    }

    @QueryHandler
    public Product on(GetProductQuery query) {
        return productRepository.findById(query.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    @QueryHandler
    public Product on(WatchProductQuery query) {
        // resultat initial de la subscription query
        return productRepository.findById(query.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }
}
