package ie.dbs.drivehub.repository;

import ie.dbs.drivehub.model.Rental;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface RentalRepository extends JpaRepository<Rental, Long> {

    List<Rental> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<Rental> findByStatus(String status);

    long countByStatus(String status);

    boolean existsByVehicleId(Long vehicleId);

    boolean existsByCustomerId(Long customerId);

    // Detects overlapping reservations for the same vehicle
    boolean existsByVehicleIdAndStatusInAndStartDateLessThanAndEndDateGreaterThan(
            Long vehicleId,
            List<String> statuses,
            LocalDate endDate,
            LocalDate startDate
    );
}