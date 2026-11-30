package nazih.youssef.inventoryservice.commands.dto;

public record AddProductRequestDTO(String name, double price, int quantity, String categoryId) {
}
