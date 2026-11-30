package nazih.youssef.commonapi.events;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class CustomerUpdatedEvent {
    private String customerId;
    private String name;
    private String address;
    private String email;
    private String phone;
}
