package nazih.youssef.commonapi.events;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class ProductStockUpdatedEvent {
    private String productId;
    private int quantity;
}
