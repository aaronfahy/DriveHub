package ie.dbs.drivehub.controller;

import ie.dbs.drivehub.service.CustomerService;
import ie.dbs.drivehub.service.EmployeeService;
import ie.dbs.drivehub.service.RentalService;
import ie.dbs.drivehub.service.VehicleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/rentals")
public class RentalController {

    private final RentalService rentalService;
    private final CustomerService customerService;
    private final VehicleService vehicleService;
    private final EmployeeService employeeService;

    public RentalController(RentalService rentalService,
                            CustomerService customerService,
                            VehicleService vehicleService,
                            EmployeeService employeeService) {

        this.rentalService = rentalService;
        this.customerService = customerService;
        this.vehicleService = vehicleService;
        this.employeeService = employeeService;
    }

    // Displays the complete rental history
    @GetMapping
    public String listRentals(Model model) {

        model.addAttribute("rentals",
                rentalService.getAllRentals());

        model.addAttribute("employees",
                employeeService.getAllEmployees()
                        .stream()
                        .filter(employee -> employee.isActive())
                        .toList());

        return "rentals/list";
    }

    @GetMapping("/new")
    public String newRental(Model model) {

        loadFormData(model);

        return "rentals/form";
    }

    // Creates a reservation using server-side validation
    @PostMapping("/save")
    public String saveRental(
            @RequestParam Long customerId,
            @RequestParam Long vehicleId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            rentalService.createRental(
                    customerId,
                    vehicleId,
                    startDate,
                    endDate
            );

            redirectAttributes.addFlashAttribute(
                    "success", "Reservation created successfully");

            return "redirect:/rentals";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

            // Preserves form values when validation fails
            model.addAttribute("customerId", customerId);
            model.addAttribute("vehicleId", vehicleId);
            model.addAttribute("startDate", startDate);
            model.addAttribute("endDate", endDate);

            loadFormData(model);

            return "rentals/form";
        }
    }

    @PostMapping("/confirm/{id}")
    public String confirmRental(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            rentalService.confirmRental(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Reservation confirmed successfully");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/rentals";
    }

    @PostMapping("/reject/{id}")
    public String rejectRental(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            rentalService.rejectRental(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Reservation rejected successfully");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/rentals";
    }

    @PostMapping("/cancel/{id}")
    public String cancelRental(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            rentalService.cancelRental(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Reservation cancelled successfully");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/rentals";
    }

    // Registers vehicle collection and the responsible employee
    @PostMapping("/pickup/{id}")
    public String pickupRental(
            @PathVariable Long id,
            @RequestParam Long employeeId,
            @RequestParam Integer pickupMileage,
            RedirectAttributes redirectAttributes) {

        try {

            rentalService.pickupRental(
                    id,
                    employeeId,
                    pickupMileage
            );

            redirectAttributes.addFlashAttribute(
                    "success", "Vehicle collected successfully");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/rentals";
    }

    // Completes the rental and updates vehicle mileage
    @PostMapping("/return/{id}")
    public String returnRental(
            @PathVariable Long id,
            @RequestParam Integer returnMileage,
            RedirectAttributes redirectAttributes) {

        try {

            rentalService.returnRental(id, returnMileage);

            redirectAttributes.addFlashAttribute(
                    "success", "Vehicle returned successfully");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/rentals";
    }

    private void loadFormData(Model model) {

        model.addAttribute("customers",
                customerService.getAllCustomers());

        // Excludes vehicles under maintenance
        model.addAttribute("vehicles",
                vehicleService.getAllVehicles()
                        .stream()
                        .filter(vehicle ->
                                !"MAINTENANCE".equals(vehicle.getStatus()))
                        .toList());

        model.addAttribute("today", LocalDate.now());
    }
}