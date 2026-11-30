package nazih.youssef.commonapi.events;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class OrderLineAddedEvent {
    private String orderId;
    private String orderLineId;
    private String productId;
    private int quantity;
    private double unitPrice;
    private double discount;
}
