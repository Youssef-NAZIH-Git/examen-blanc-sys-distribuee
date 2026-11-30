package nazih.youssef.customerservice.commands.dto;

public record UpdateCustomerRequestDTO(String customerId, String name, String address, String email, String phone) {
}
