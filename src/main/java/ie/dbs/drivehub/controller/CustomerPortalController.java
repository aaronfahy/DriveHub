package ie.dbs.drivehub.controller;

import ie.dbs.drivehub.model.User;
import ie.dbs.drivehub.model.Vehicle;
import ie.dbs.drivehub.repository.UserRepository;
import ie.dbs.drivehub.service.CategoryService;
import ie.dbs.drivehub.service.VehicleService;
import ie.dbs.drivehub.service.RentalService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/customer")
public class CustomerPortalController {

    private final VehicleService vehicleService;
    private final CategoryService categoryService;
    private final RentalService rentalService;
    private final UserRepository userRepository;

    public CustomerPortalController(
            VehicleService vehicleService,
            CategoryService categoryService,
            RentalService rentalService,
            UserRepository userRepository) {

        this.vehicleService = vehicleService;
        this.categoryService = categoryService;
        this.rentalService = rentalService;
        this.userRepository = userRepository;
    }

    // Displays vehicles available for customer reservations
    @GetMapping("/vehicles")
    public String browseVehicles(
            @RequestParam(required = false) Long categoryId,
            Model model) {

        List<Vehicle> vehicles = vehicleService
                .getAllVehicles()
                .stream()

                // Excludes vehicles under maintenance
                .filter(vehicle ->
                        !"MAINTENANCE".equals(vehicle.getStatus()))

                // Applies the selected category filter
                .filter(vehicle ->
                        categoryId == null
                                || categoryId.equals(
                                vehicle.getCategory().getId()))

                .toList();

        model.addAttribute("vehicles", vehicles);

        model.addAttribute("categories",
                categoryService.getAllCategories());

        model.addAttribute("selectedCategory", categoryId);

        return "customer/vehicles";
    }

    // Displays the reservation form for the selected vehicle
    @GetMapping("/reservations/new/{id}")
    public String newReservation(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            loadReservationData(id, model);

            return "customer/reservation";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/customer/vehicles";
        }
    }

    // Creates a reservation for the authenticated customer
    @PostMapping("/reservations/save")
    public String saveReservation(
            @RequestParam Long vehicleId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            Long customerId =
                    getAuthenticatedCustomerId(authentication);

            // Reuses existing availability and pricing validation
            rentalService.createRental(
                    customerId,
                    vehicleId,
                    startDate,
                    endDate
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Reservation submitted successfully. Awaiting confirmation."
            );

            return "redirect:/customer/reservations";

        } catch (IllegalArgumentException e) {

            try {

                loadReservationData(vehicleId, model);

            } catch (IllegalArgumentException vehicleError) {

                redirectAttributes.addFlashAttribute(
                        "error", vehicleError.getMessage());

                return "redirect:/customer/vehicles";
            }

            // Preserves selected dates when validation fails
            model.addAttribute("error", e.getMessage());
            model.addAttribute("startDate", startDate);
            model.addAttribute("endDate", endDate);

            return "customer/reservation";
        }
    }

    // Displays only reservations belonging to the current customer
    @GetMapping("/reservations")
    public String myReservations(
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            Long customerId =
                    getAuthenticatedCustomerId(authentication);

            model.addAttribute(
                    "rentals",
                    rentalService.getCustomerRentals(customerId)
            );

            return "customer/reservations";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/customer/vehicles";
        }
    }

    // Cancels an eligible reservation owned by the current customer
    @PostMapping("/reservations/cancel/{id}")
    public String cancelReservation(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            Long customerId =
                    getAuthenticatedCustomerId(authentication);

            rentalService.cancelCustomerRental(
                    id,
                    customerId
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Reservation cancelled successfully"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/customer/reservations";
    }

    // Resolves customer identity from the authenticated account
    private Long getAuthenticatedCustomerId(
            Authentication authentication) {

        User user = userRepository
                .findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Account not found"));

        // Prevents access through invalid customer accounts
        if (!user.isEnabled()
                || !"CUSTOMER".equals(user.getRole())
                || user.getCustomer() == null) {

            throw new IllegalArgumentException(
                    "Invalid customer account");
        }

        return user.getCustomer().getId();
    }

    private void loadReservationData(
            Long vehicleId,
            Model model) {

        Vehicle vehicle =
                vehicleService.getVehicleById(vehicleId);

        // Prevents bookings for vehicles under maintenance
        if ("MAINTENANCE".equals(vehicle.getStatus())) {

            throw new IllegalArgumentException(
                    "This vehicle is currently under maintenance");
        }

        model.addAttribute("vehicle", vehicle);
        model.addAttribute("today", LocalDate.now());
    }
}