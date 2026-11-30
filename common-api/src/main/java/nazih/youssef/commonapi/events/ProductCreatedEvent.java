package nazih.youssef.commonapi.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nazih.youssef.commonapi.enums.ProductStatus;

@Getter @AllArgsConstructor
public class ProductCreatedEvent {
    private String productId;
    private String name;
    private double price;
    private int quantity;
    private ProductStatus status;
    private String categoryId;
}
