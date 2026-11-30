package nazih.youssef.commonapi.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nazih.youssef.commonapi.enums.ProductStatus;

@Getter @AllArgsConstructor
public class ProductStatusUpdatedEvent {
    private String productId;
    private ProductStatus status;
}
