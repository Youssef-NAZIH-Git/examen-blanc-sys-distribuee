package nazih.youssef.inventoryservice.commands.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter @AllArgsConstructor
public class AddProductCommand {
    @TargetAggregateIdentifier
    private String id;
    private String name;
    private double price;
    private int quantity;
    private String categoryId;
}
