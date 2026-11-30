package nazih.youssef.orderservice.commands.dto;

import nazih.youssef.commonapi.enums.OrderStatus;

public record UpdateOrderStatusRequestDTO(String orderId, OrderStatus status) {
}
