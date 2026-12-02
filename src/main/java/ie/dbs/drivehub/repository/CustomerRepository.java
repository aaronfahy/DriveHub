package ie.dbs.drivehub.repository;

import ie.dbs.drivehub.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByDrivingLicenceIgnoreCase(String drivingLicence);
}