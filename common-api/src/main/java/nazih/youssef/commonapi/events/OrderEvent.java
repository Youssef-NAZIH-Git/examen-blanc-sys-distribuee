package nazih.youssef.commonapi.events;

import java.util.Date;

// message publie dans le topic kafka ORDERS quand une commande est activee
public record OrderEvent(String orderId, String customerId, double total, Date date) {
}
