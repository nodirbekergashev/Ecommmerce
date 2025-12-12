package uz.pdp.ecommerce.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.pdp.ecommerce.entity.Address;

public interface AddressRepository extends JpaRepository<Address, Long> {
}
