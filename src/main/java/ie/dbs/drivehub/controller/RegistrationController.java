package ie.dbs.drivehub.controller;

import ie.dbs.drivehub.model.Customer;
import ie.dbs.drivehub.service.CustomerRegistrationService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/register")
public class RegistrationController {

    private final CustomerRegistrationService registrationService;

    public RegistrationController(
            CustomerRegistrationService registrationService) {

        this.registrationService = registrationService;
    }

    // Restricts registration to permitted customer fields
    @InitBinder("customer")
    public void configureBinding(WebDataBinder binder) {

        binder.setAllowedFields(
                "fullName",
                "email",
                "phone",
                "drivingLicence",
                "licenceExpiryDate",
                "address"
        );
    }

    // Displays the customer registration form
    @GetMapping
    public String registrationForm(Model model) {

        model.addAttribute("customer", new Customer());

        return "register";
    }

    // Validates and creates a new customer account
    @PostMapping
    public String registerCustomer(
            @Valid @ModelAttribute("customer") Customer customer,
            BindingResult bindingResult,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {

            return "register";
        }

        try {

            registrationService.registerCustomer(
                    customer,
                    password,
                    confirmPassword
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Account created successfully. You can now sign in."
            );

            return "redirect:/login";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

            return "register";

        } catch (DataIntegrityViolationException e) {

            // Handles conflicting registration records
            model.addAttribute(
                    "error",
                    "Registration could not be completed. Please check your details."
            );

            return "register";
        }
    }
}