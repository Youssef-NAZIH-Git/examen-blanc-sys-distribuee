package nazih.youssef.commonapi.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nazih.youssef.commonapi.enums.OrderStatus;

@Getter @AllArgsConstructor
public class OrderStatusUpdatedEvent {
    private String orderId;
    private OrderStatus status;
}
