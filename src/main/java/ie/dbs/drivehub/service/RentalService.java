package ie.dbs.drivehub.service;

import ie.dbs.drivehub.model.Customer;
import ie.dbs.drivehub.model.Employee;
import ie.dbs.drivehub.model.Rental;
import ie.dbs.drivehub.model.Vehicle;
import ie.dbs.drivehub.repository.CustomerRepository;
import ie.dbs.drivehub.repository.EmployeeRepository;
import ie.dbs.drivehub.repository.RentalRepository;
import ie.dbs.drivehub.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class RentalService {

    private final RentalRepository rentalRepository;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final EmployeeRepository employeeRepository;

    public RentalService(RentalRepository rentalRepository,
                         CustomerRepository customerRepository,
                         VehicleRepository vehicleRepository,
                         EmployeeRepository employeeRepository) {

        this.rentalRepository = rentalRepository;
        this.customerRepository = customerRepository;
        this.vehicleRepository = vehicleRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<Rental> getAllRentals() {
        return rentalRepository.findAll();
    }

    public Rental getRentalById(Long id) {
        return rentalRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Rental not found"));
    }

    @Transactional
    public Rental createRental(Long customerId,
                               Long vehicleId,
                               LocalDate startDate,
                               LocalDate endDate) {

        if (customerId == null || vehicleId == null) {
            throw new IllegalArgumentException(
                    "Customer and vehicle are required");
        }

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer not found"));

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Vehicle not found"));

        // Validates the requested rental period
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Both rental dates are required");
        }

        if (startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Start date cannot be in the past");
        }

        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException(
                    "End date must be after the start date");
        }

        // Ensures the licence remains valid throughout the rental
        if (customer.getLicenceExpiryDate() == null
                || customer.getLicenceExpiryDate().isBefore(endDate)) {

            throw new IllegalArgumentException(
                    "Driving licence must be valid throughout the rental");
        }

        if ("MAINTENANCE".equals(vehicle.getStatus())) {
            throw new IllegalArgumentException(
                    "Vehicle is currently under maintenance");
        }

        // Checks for overlapping reservations
        boolean overlappingRental = rentalRepository
                .existsByVehicleIdAndStatusInAndStartDateLessThanAndEndDateGreaterThan(
                        vehicleId,
                        List.of("PENDING", "CONFIRMED", "ACTIVE"),
                        endDate,
                        startDate
                );

        if (overlappingRental) {
            throw new IllegalArgumentException(
                    "Vehicle is already reserved for the selected dates");
        }

        // Calculates the total using the vehicle daily rate
        long rentalDays = ChronoUnit.DAYS.between(startDate, endDate);

        BigDecimal totalPrice = vehicle.getDailyRate()
                .multiply(BigDecimal.valueOf(rentalDays));

        if (totalPrice.precision() - totalPrice.scale() > 10) {
            throw new IllegalArgumentException(
                    "Rental total exceeds the permitted amount");
        }

        Rental rental = new Rental();

        rental.setCustomer(customer);
        rental.setVehicle(vehicle);
        rental.setStartDate(startDate);
        rental.setEndDate(endDate);
        rental.setTotalPrice(totalPrice);
        rental.setStatus("PENDING");

        return rentalRepository.save(rental);
    }

    @Transactional
    public void confirmRental(Long id) {

        Rental rental = getRentalById(id);

        // Only pending reservations can be confirmed
        if (!"PENDING".equals(rental.getStatus())) {
            throw new IllegalArgumentException(
                    "Only pending reservations can be confirmed");
        }

        if (rental.getStartDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Cannot confirm an expired reservation");
        }

        if ("MAINTENANCE".equals(rental.getVehicle().getStatus())) {
            throw new IllegalArgumentException(
                    "Vehicle is currently under maintenance");
        }

        rental.setStatus("CONFIRMED");

        rentalRepository.save(rental);
    }

    @Transactional
    public void rejectRental(Long id) {

        Rental rental = getRentalById(id);

        // Only pending reservations can be rejected
        if (!"PENDING".equals(rental.getStatus())) {
            throw new IllegalArgumentException(
                    "Only pending reservations can be rejected");
        }

        rental.setStatus("REJECTED");

        rentalRepository.save(rental);
    }

    @Transactional
    public void cancelRental(Long id) {

        Rental rental = getRentalById(id);

        // Prevents cancellation after vehicle collection
        if (!List.of("PENDING", "CONFIRMED")
                .contains(rental.getStatus())) {

            throw new IllegalArgumentException(
                    "This reservation cannot be cancelled");
        }

        rental.setStatus("CANCELLED");

        rentalRepository.save(rental);
    }

    @Transactional
    public void pickupRental(Long id,
                             Long employeeId,
                             Integer pickupMileage) {

        Rental rental = getRentalById(id);

        Vehicle vehicle = rental.getVehicle();

        // Only confirmed reservations can be collected
        if (!"CONFIRMED".equals(rental.getStatus())) {
            throw new IllegalArgumentException(
                    "Only confirmed reservations can be collected");
        }

        LocalDate today = LocalDate.now();

        // Prevents collection outside the reserved period
        if (today.isBefore(rental.getStartDate())
                || !today.isBefore(rental.getEndDate())) {

            throw new IllegalArgumentException(
                    "Vehicle collection is outside the rental period");
        }

        if (!"AVAILABLE".equals(vehicle.getStatus())) {
            throw new IllegalArgumentException(
                    "Vehicle is not available for collection");
        }

        // Rechecks the licence before releasing the vehicle
        if (rental.getCustomer().getLicenceExpiryDate() == null
                || rental.getCustomer().getLicenceExpiryDate()
                .isBefore(rental.getEndDate())) {

            throw new IllegalArgumentException(
                    "Driving licence is no longer valid for this rental");
        }

        if (employeeId == null) {
            throw new IllegalArgumentException(
                    "An employee must be selected");
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee not found"));

        if (!employee.isActive()) {
            throw new IllegalArgumentException(
                    "Employee is not active");
        }

        // Prevents the recorded mileage from decreasing
        if (pickupMileage == null
                || pickupMileage < vehicle.getMileage()) {

            throw new IllegalArgumentException(
                    "Invalid pickup mileage");
        }

        rental.setEmployee(employee);
        rental.setPickupMileage(pickupMileage);
        rental.setStatus("ACTIVE");

        vehicle.setMileage(pickupMileage);
        vehicle.setStatus("RENTED");

        vehicleRepository.save(vehicle);
        rentalRepository.save(rental);
    }

    @Transactional
    public void returnRental(Long id, Integer returnMileage) {

        Rental rental = getRentalById(id);

        Vehicle vehicle = rental.getVehicle();

        // Only active rentals can be completed
        if (!"ACTIVE".equals(rental.getStatus())) {
            throw new IllegalArgumentException(
                    "Only active rentals can be completed");
        }

        // Validates the mileage recorded during the return
        if (returnMileage == null
                || rental.getPickupMileage() == null
                || returnMileage < rental.getPickupMileage()
                || returnMileage < vehicle.getMileage()) {

            throw new IllegalArgumentException(
                    "Invalid return mileage");
        }

        rental.setReturnMileage(returnMileage);
        rental.setStatus("COMPLETED");

        // Makes the vehicle available for future rentals
        vehicle.setMileage(returnMileage);
        vehicle.setStatus("AVAILABLE");

        vehicleRepository.save(vehicle);
        rentalRepository.save(rental);
    }
    // Returns only reservations belonging to the authenticated customer
    public List<Rental> getCustomerRentals(Long customerId) {

        return rentalRepository
                .findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    // Allows customers to cancel only their own eligible reservations
    @Transactional
    public void cancelCustomerRental(Long rentalId, Long customerId) {

        Rental rental = getRentalById(rentalId);

        // Verifies reservation ownership
        if (!rental.getCustomer().getId().equals(customerId)) {

            throw new IllegalArgumentException(
                    "Reservation not found");
        }

        // Restricts cancellation to pending or confirmed reservations
        if (!"PENDING".equals(rental.getStatus())
                && !"CONFIRMED".equals(rental.getStatus())) {

            throw new IllegalArgumentException(
                    "This reservation cannot be cancelled");
        }

        rental.setStatus("CANCELLED");

        rentalRepository.save(rental);
    }
}