package uz.pdp.ecommerce.dto.payment;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Builder;
import lombok.Data;
import uz.pdp.ecommerce.common.enums.PaymentStatus;

import java.time.Instant;

/**
 * DTO representing an event notification received from the external payment gateway (Webhook).
 * This data is used by the PaymentService.handleWebhook() to asynchronously update payment and order status.
 */
@Data
@Builder

public class WebhookEventDto {
    /** The unique ID of the event from the payment gateway (to prevent processing the same event twice). */
    private String eventId;

    /** The type of event (e.g., "charge.succeeded", "payment_intent.failed", "refund.created"). */
    private String eventType;

    /** The unique payment reference ID used by the gateway (links back to your Payment entity). */
    private String gatewayPaymentRef;

    /** The time the event occurred at the gateway. */
    private Instant timestamp;

    /**
     * The new, confirmed status of the transaction as derived from the event data.
     * This status is mapped from the PG's specific event type to your internal PaymentStatus enum.
     */
    private PaymentStatus newStatus;

    /**
     * The raw payload of the webhook event, often required for validation and detailed parsing.
     * This is usually the raw JSON body from the gateway.
     */
    private JsonNode rawPayload;

    /** Optional: Additional context about the event (e.g., a failure reason). */
    private String reason;
}