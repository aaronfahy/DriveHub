package ie.dbs.drivehub.controller;

import ie.dbs.drivehub.model.Customer;
import ie.dbs.drivehub.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // Displays all registered customers
    @GetMapping
    public String listCustomers(Model model) {

        model.addAttribute("customers",
                customerService.getAllCustomers());

        return "customers/list";
    }

    @GetMapping("/new")
    public String newCustomer(Model model) {

        model.addAttribute("customer", new Customer());

        return "customers/form";
    }

    // Retrieves customer information for editing
    @GetMapping("/edit/{id}")
    public String editCustomer(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            model.addAttribute("customer",
                    customerService.getCustomerById(id));

            return "customers/form";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/customers";
        }
    }

    // Validates customer details before saving
    @PostMapping("/save")
    public String saveCustomer(
            @Valid @ModelAttribute("customer") Customer customer,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "customers/form";
        }

        try {
            customerService.saveCustomer(customer);

            redirectAttributes.addFlashAttribute(
                    "success", "Customer saved successfully");

            return "redirect:/customers";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());

            return "customers/form";
        }
    }

    // Handles deletion restrictions and displays feedback
    @PostMapping("/delete/{id}")
    public String deleteCustomer(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            customerService.deleteCustomer(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Customer deleted successfully");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/customers";
    }
}