// src/main/java/uz/pdp/ecommerce/dto/order/OrderUpdateDto.java
package uz.pdp.ecommerce.dto.order;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.ecommerce.common.enums.DeliveryType;
import uz.pdp.ecommerce.common.enums.OrderStatus;
import uz.pdp.ecommerce.common.enums.PaymentStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderUpdateDto {

    private DeliveryType deliveryType;

    private OrderStatus status;

    private PaymentStatus paymentStatus;

    private String trackingNumber;

    private String transactionId;

    @Size(max = 500)
    private String notes;

    @Size(max = 500)
    private String cancellationReason;
}