package nazih.youssef.orderservice.commands.dto;

public record AddOrderLineRequestDTO(String orderId, String productId, int quantity,
                                     double unitPrice, double discount) {
}
