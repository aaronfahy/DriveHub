package ie.dbs.drivehub.controller;

import ie.dbs.drivehub.model.Vehicle;
import ie.dbs.drivehub.service.VehicleService;
import ie.dbs.drivehub.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;
    private final CategoryService categoryService;

    public VehicleController(VehicleService vehicleService,
                             CategoryService categoryService) {
        this.vehicleService = vehicleService;
        this.categoryService = categoryService;
    }

    // Lists vehicles with optional category and status filters
    @GetMapping
    public String listVehicles(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String status,
            Model model) {

        var vehicles = vehicleService.getAllVehicles();

        if (categoryId != null) {
            vehicles = vehicles.stream()
                    .filter(vehicle -> vehicle.getCategory()
                            .getId().equals(categoryId))
                    .toList();
        }

        if (status != null && !status.isBlank()) {
            vehicles = vehicles.stream()
                    .filter(vehicle -> vehicle.getStatus().equals(status))
                    .toList();
        }

        model.addAttribute("vehicles", vehicles);
        model.addAttribute("categories",
                categoryService.getAllCategories());
        model.addAttribute("selectedCategory", categoryId);
        model.addAttribute("selectedStatus", status);

        return "vehicles/list";
    }

    @GetMapping("/new")
    public String newVehicle(Model model) {

        model.addAttribute("vehicle", new Vehicle());
        loadCategories(model);

        return "vehicles/form";
    }

    @GetMapping("/edit/{id}")
    public String editVehicle(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            model.addAttribute("vehicle",
                    vehicleService.getVehicleById(id));

            loadCategories(model);

            return "vehicles/form";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/vehicles";
        }
    }

    // Validates vehicle information before saving
    @PostMapping("/save")
    public String saveVehicle(
            @Valid @ModelAttribute("vehicle") Vehicle vehicle,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            loadCategories(model);
            return "vehicles/form";
        }

        try {
            vehicleService.saveVehicle(vehicle);

            redirectAttributes.addFlashAttribute(
                    "success", "Vehicle saved successfully");

            return "redirect:/vehicles";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            loadCategories(model);

            return "vehicles/form";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteVehicle(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            vehicleService.deleteVehicle(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Vehicle deleted successfully");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/vehicles";
    }

    // Provides categories whenever the vehicle form is displayed
    private void loadCategories(Model model) {
        model.addAttribute("categories",
                categoryService.getAllCategories());
    }
}