package ie.dbs.drivehub.service;

import ie.dbs.drivehub.model.Vehicle;
import ie.dbs.drivehub.repository.VehicleRepository;
import ie.dbs.drivehub.repository.CategoryRepository;
import ie.dbs.drivehub.repository.RentalRepository;
import org.springframework.stereotype.Service;

import java.time.Year;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final CategoryRepository categoryRepository;
    private final RentalRepository rentalRepository;

    // Defines the permitted vehicle images
    private static final Set<String> ALLOWED_IMAGES = Set.of(
            "/images/vehicles/golf.jpg",
            "/images/vehicles/bmw.jpg",
            "/images/vehicles/range-rover.jpg",
            "/images/vehicles/porsche.jpg",
            "/images/vehicles/tesla.jpg",
            "/images/vehicles/mercedes.jpg"
    );

    public VehicleService(VehicleRepository vehicleRepository,
                          CategoryRepository categoryRepository,
                          RentalRepository rentalRepository) {
        this.vehicleRepository = vehicleRepository;
        this.categoryRepository = categoryRepository;
        this.rentalRepository = rentalRepository;
    }

    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    public Vehicle getVehicleById(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Vehicle not found"));
    }

    public List<Vehicle> getVehiclesByCategory(Long categoryId) {
        return vehicleRepository.findByCategoryId(categoryId);
    }

    public List<Vehicle> getVehiclesByStatus(String status) {
        return vehicleRepository.findByStatus(status);
    }

    public Vehicle saveVehicle(Vehicle vehicle) {

        vehicle.setBrand(vehicle.getBrand().trim());
        vehicle.setModel(vehicle.getModel().trim());

        // Keeps registration numbers consistent
        vehicle.setRegistrationNumber(
                vehicle.getRegistrationNumber()
                        .trim().toUpperCase(Locale.ROOT));

        // Prevents duplicate vehicle registrations
        boolean duplicate = vehicleRepository.findAll()
                .stream()
                .anyMatch(existing ->
                        existing.getRegistrationNumber()
                                .equalsIgnoreCase(vehicle.getRegistrationNumber())
                                && !existing.getId().equals(vehicle.getId()));

        if (duplicate) {
            throw new IllegalArgumentException(
                    "Registration number already exists");
        }

        // Rejects invalid manufacturing years
        if (vehicle.getYear() > Year.now().getValue() + 1) {
            throw new IllegalArgumentException(
                    "Invalid vehicle year");
        }

        // Ensures the selected category exists
        if (vehicle.getCategory() == null
                || vehicle.getCategory().getId() == null) {
            throw new IllegalArgumentException(
                    "Please select a category");
        }

        vehicle.setCategory(categoryRepository
                .findById(vehicle.getCategory().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found")));

        // Validates the selected vehicle image
        String imageUrl = vehicle.getImageUrl();

        if (imageUrl == null || imageUrl.isBlank()) {

            vehicle.setImageUrl(null);

        } else {

            imageUrl = imageUrl.trim();

            if (!ALLOWED_IMAGES.contains(imageUrl)) {
                throw new IllegalArgumentException(
                        "Invalid vehicle image");
            }

            vehicle.setImageUrl(imageUrl);
        }

        if (vehicle.getId() != null) {

            Vehicle existing = getVehicleById(vehicle.getId());

            // Prevents mileage from being reduced
            if (vehicle.getMileage() < existing.getMileage()) {
                throw new IllegalArgumentException(
                        "Mileage cannot be lower than the current mileage");
            }

            // Rental status is managed by the rental workflow
            if ("RENTED".equals(existing.getStatus())) {
                throw new IllegalArgumentException(
                        "Cannot edit a vehicle that is currently rented");
            }
        }

        if ("RENTED".equals(vehicle.getStatus())) {
            throw new IllegalArgumentException(
                    "Rental status is managed through reservations");
        }

        return vehicleRepository.save(vehicle);
    }

    public void deleteVehicle(Long id) {

        Vehicle vehicle = getVehicleById(id);

        // Preserves the vehicle rental history
        if (rentalRepository.existsByVehicleId(id)) {
            throw new IllegalArgumentException(
                    "Cannot delete a vehicle with rental history");
        }

        vehicleRepository.delete(vehicle);
    }
}