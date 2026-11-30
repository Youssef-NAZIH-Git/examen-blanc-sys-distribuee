package nazih.youssef.commonapi.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nazih.youssef.commonapi.enums.OrderStatus;

@Getter @AllArgsConstructor
public class OrderCreatedEvent {
    private String orderId;
    private String customerId;
    private String deliveryAddress;
    private OrderStatus status;
}
