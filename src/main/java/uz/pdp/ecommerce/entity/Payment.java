package uz.pdp.ecommerce.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import uz.pdp.ecommerce.common.base.BaseEntity;
import uz.pdp.ecommerce.common.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Main entity to record a single payment transaction.
 * This links an Order to the external Payment Gateway reference.
 */
@Entity
@Table(name = "payments")
@Getter
@Setter
public class Payment extends BaseEntity {

    // Unique ID provided by the external payment gateway (e.g., Stripe Charge ID, PayPal ID)
    @Column(unique = true, nullable = false)
    private String gatewayPaymentRef;

    // The internal order ID this payment is covering. (Using a Long if Order is not yet defined)
    @Column(nullable = false)
    private Long orderId;

    // The payment method used for this transaction
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "method_id", nullable = false)
    private PaymentMethod method;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status = PaymentStatus.PENDING;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(length = 3, nullable = false)
    private String currency = "USD";

    // The fee charged by the payment gateway for this transaction
    @Column(precision = 19, scale = 4)
    private BigDecimal gatewayFee;

    // Timestamp when the payment status was finalized (e.g., SUCCESS or FAILED)
    private Instant paidAt;

    // Optional: stores a summary of the gateway's response for debugging and auditing
    @Column(columnDefinition = "TEXT")
    private String gatewayResponseSummary;
}