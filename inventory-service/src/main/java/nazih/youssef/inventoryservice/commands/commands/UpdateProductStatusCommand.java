package nazih.youssef.inventoryservice.commands.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nazih.youssef.commonapi.enums.ProductStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter @AllArgsConstructor
public class UpdateProductStatusCommand {
    @TargetAggregateIdentifier
    private String id;
    private ProductStatus status;
}
