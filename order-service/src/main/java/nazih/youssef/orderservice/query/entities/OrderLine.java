package nazih.youssef.orderservice.query.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.*;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderLine {
    @Id
    private String id;
    private int quantity;
    private double unitPrice;
    private double discount; // en pourcentage
    private String productId;
    @ManyToOne
    private Order order;
}
