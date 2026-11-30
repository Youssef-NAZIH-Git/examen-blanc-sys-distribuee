package nazih.youssef.orderservice.commands.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter @AllArgsConstructor
public class AddOrderLineCommand {
    @TargetAggregateIdentifier
    private String id;
    private String orderLineId;
    private String productId;
    private int quantity;
    private double unitPrice;
    private double discount;
}
