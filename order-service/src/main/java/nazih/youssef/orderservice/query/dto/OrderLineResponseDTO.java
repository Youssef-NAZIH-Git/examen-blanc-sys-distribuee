package nazih.youssef.orderservice.query.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

// classe et non record : xstream ne sait pas reconstruire un record
@Getter @AllArgsConstructor
public class OrderLineResponseDTO {
    private String id;
    private String productId;
    private String productName;
    private int quantity;
    private double unitPrice;
    private double discount;
}
