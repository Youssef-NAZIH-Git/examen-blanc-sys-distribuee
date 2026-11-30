package nazih.youssef.inventoryservice.commands.dto;

import nazih.youssef.commonapi.enums.ProductStatus;

public record UpdateProductStatusRequestDTO(String productId, ProductStatus status) {
}
