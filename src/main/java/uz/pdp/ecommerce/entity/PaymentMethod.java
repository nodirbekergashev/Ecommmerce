package uz.pdp.ecommerce.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import uz.pdp.ecommerce.common.base.BaseEntity;


@Entity
@Table(name = "payment_methods")
@Getter
@Setter
public class PaymentMethod extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String name;
}
