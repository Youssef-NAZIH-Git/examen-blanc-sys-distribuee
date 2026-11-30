package nazih.youssef.orderservice.query.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class GetOrderDetailsQuery {
    private String orderId;
}
