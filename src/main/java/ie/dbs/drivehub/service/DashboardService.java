package ie.dbs.drivehub.service;

import ie.dbs.drivehub.model.Rental;
import ie.dbs.drivehub.repository.CustomerRepository;
import ie.dbs.drivehub.repository.EmployeeRepository;
import ie.dbs.drivehub.repository.RentalRepository;
import ie.dbs.drivehub.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class DashboardService {

    private final VehicleRepository vehicleRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final RentalRepository rentalRepository;

    public DashboardService(
            VehicleRepository vehicleRepository,
            CustomerRepository customerRepository,
            EmployeeRepository employeeRepository,
            RentalRepository rentalRepository) {

        this.vehicleRepository = vehicleRepository;
        this.customerRepository = customerRepository;
        this.employeeRepository = employeeRepository;
        this.rentalRepository = rentalRepository;
    }

    // Returns the total number of registered vehicles
    public long getTotalVehicles() {

        return vehicleRepository.count();
    }

    // Counts vehicles available for collection
    public long getAvailableVehicles() {

        return vehicleRepository.countByStatus("AVAILABLE");
    }

    // Counts vehicles currently rented
    public long getRentedVehicles() {

        return vehicleRepository.countByStatus("RENTED");
    }

    // Counts vehicles undergoing maintenance
    public long getMaintenanceVehicles() {

        return vehicleRepository.countByStatus("MAINTENANCE");
    }

    // Returns the total number of registered customers
    public long getTotalCustomers() {

        return customerRepository.count();
    }

    // Counts employees currently active
    public long getActiveEmployees() {

        return employeeRepository.countByActiveTrue();
    }

    // Counts reservations awaiting approval
    public long getPendingReservations() {

        return rentalRepository.countByStatus("PENDING");
    }

    // Counts confirmed reservations awaiting collection
    public long getConfirmedReservations() {

        return rentalRepository.countByStatus("CONFIRMED");
    }

    // Counts rentals currently in progress
    public long getActiveRentals() {

        return rentalRepository.countByStatus("ACTIVE");
    }

    // Counts successfully completed rentals
    public long getCompletedRentals() {

        return rentalRepository.countByStatus("COMPLETED");
    }

    // Calculates the total value of completed rentals
    public BigDecimal getTotalRevenue() {

        return rentalRepository
                .findByStatus("COMPLETED")
                .stream()
                .map(Rental::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}