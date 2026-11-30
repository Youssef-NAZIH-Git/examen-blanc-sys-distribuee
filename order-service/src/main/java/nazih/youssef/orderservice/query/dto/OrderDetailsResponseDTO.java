package nazih.youssef.orderservice.query.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nazih.youssef.orderservice.query.entities.Customer;
import nazih.youssef.orderservice.query.entities.Order;

import java.util.List;

// classe et non record : xstream ne sait pas reconstruire un record
@Getter @AllArgsConstructor
public class OrderDetailsResponseDTO {
    private Order order;
    private Customer customer;
    private List<OrderLineResponseDTO> lines;
}
