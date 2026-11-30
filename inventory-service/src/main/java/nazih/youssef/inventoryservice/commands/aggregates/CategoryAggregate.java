package nazih.youssef.inventoryservice.commands.aggregates;

import lombok.extern.slf4j.Slf4j;
import nazih.youssef.commonapi.events.CategoryCreatedEvent;
import nazih.youssef.inventoryservice.commands.commands.AddCategoryCommand;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@Slf4j
public class CategoryAggregate {
    @AggregateIdentifier
    private String categoryId;
    private String name;
    private String description;

    public CategoryAggregate() {
        // obligatoire pour Axon
    }

    @CommandHandler
    public CategoryAggregate(AddCategoryCommand command) {
        log.info("AddCategoryCommand received");
        if (command.getName() == null || command.getName().isBlank())
            throw new IllegalArgumentException("Category name is required");
        AggregateLifecycle.apply(new CategoryCreatedEvent(
                command.getId(),
                command.getName(),
                command.getDescription()));
    }

    @EventSourcingHandler
    public void on(CategoryCreatedEvent event) {
        log.info("CategoryCreatedEvent occurred");
        this.categoryId = event.getCategoryId();
        this.name = event.getName();
        this.description = event.getDescription();
    }
}
