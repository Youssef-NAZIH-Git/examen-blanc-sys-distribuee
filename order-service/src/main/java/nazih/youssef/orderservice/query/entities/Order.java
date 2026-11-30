package nazih.youssef.orderservice.query.entities;

import jakarta.persistence.*;
import lombok.*;
import nazih.youssef.commonapi.enums.OrderStatus;

import java.time.Instant;

@Entity
@Table(name = "orders") // order est un mot reserve en SQL
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Order {
    @Id
    private String id;
    private Instant orderDate;
    private Instant deliveryDate;
    private String deliveryAddress;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    private String customerId;
    private double total;
}
