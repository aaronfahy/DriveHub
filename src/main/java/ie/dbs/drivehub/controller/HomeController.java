package ie.dbs.drivehub.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // Redirects authenticated users according to their assigned role
    @GetMapping("/")
    public String home(Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            return "redirect:/login";
        }

        // Administrators access the business dashboard
        if (authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"))) {

            return "redirect:/dashboard";
        }

        // Employees access rental management
        if (authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_EMPLOYEE"))) {

            return "redirect:/rentals";
        }

        // Customers access the vehicle catalogue
        if (authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_CUSTOMER"))) {

            return "redirect:/customer/vehicles";
        }

        return "redirect:/login?error";
    }
}