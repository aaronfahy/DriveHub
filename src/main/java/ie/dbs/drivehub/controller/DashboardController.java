package ie.dbs.drivehub.controller;

import ie.dbs.drivehub.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(
            DashboardService dashboardService) {

        this.dashboardService = dashboardService;
    }

    // Loads business statistics for the administrator
    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        // Fleet statistics
        model.addAttribute("totalVehicles",
                dashboardService.getTotalVehicles());

        model.addAttribute("availableVehicles",
                dashboardService.getAvailableVehicles());

        model.addAttribute("rentedVehicles",
                dashboardService.getRentedVehicles());

        model.addAttribute("maintenanceVehicles",
                dashboardService.getMaintenanceVehicles());

        // Customer and employee statistics
        model.addAttribute("totalCustomers",
                dashboardService.getTotalCustomers());

        model.addAttribute("activeEmployees",
                dashboardService.getActiveEmployees());

        // Reservation statistics
        model.addAttribute("pendingReservations",
                dashboardService.getPendingReservations());

        model.addAttribute("confirmedReservations",
                dashboardService.getConfirmedReservations());

        model.addAttribute("activeRentals",
                dashboardService.getActiveRentals());

        model.addAttribute("completedRentals",
                dashboardService.getCompletedRentals());

        // Financial summary
        model.addAttribute("totalRevenue",
                dashboardService.getTotalRevenue());

        return "dashboard";
    }
}