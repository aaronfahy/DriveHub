package ie.dbs.drivehub.repository;

import ie.dbs.drivehub.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Retrieves the account associated with the login email
    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    Optional<User> findByCustomerId(Long customerId);

    Optional<User> findByEmployeeId(Long employeeId);
}