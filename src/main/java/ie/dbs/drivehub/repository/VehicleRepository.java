package ie.dbs.drivehub.repository;

import ie.dbs.drivehub.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);

    // Supports filtering vehicles by category and status
    List<Vehicle> findByCategoryId(Long categoryId);

    List<Vehicle> findByStatus(String status);

    long countByStatus(String status);

    boolean existsByCategoryId(Long categoryId);
}