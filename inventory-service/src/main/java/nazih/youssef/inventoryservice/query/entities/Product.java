package nazih.youssef.inventoryservice.query.entities;

import jakarta.persistence.*;
import lombok.*;
import nazih.youssef.commonapi.enums.ProductStatus;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {
    @Id
    private String id;
    private String name;
    private double price;
    private int quantity;
    @Enumerated(EnumType.STRING)
    private ProductStatus status;
    @ManyToOne
    private Category category;
}
