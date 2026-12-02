package ie.dbs.drivehub.controller;

import ie.dbs.drivehub.model.Employee;
import ie.dbs.drivehub.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // Displays active and inactive employees
    @GetMapping
    public String listEmployees(Model model) {

        model.addAttribute("employees",
                employeeService.getAllEmployees());

        return "employees/list";
    }

    @GetMapping("/new")
    public String newEmployee(Model model) {

        model.addAttribute("employee", new Employee());

        return "employees/form";
    }

    @GetMapping("/edit/{id}")
    public String editEmployee(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            model.addAttribute("employee",
                    employeeService.getEmployeeById(id));

            return "employees/form";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/employees";
        }
    }

    // Validates employee details before saving
    @PostMapping("/save")
    public String saveEmployee(
            @Valid @ModelAttribute("employee") Employee employee,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "employees/form";
        }

        try {

            // Preserves the existing employment status
            if (employee.getId() != null) {
                Employee existing = employeeService
                        .getEmployeeById(employee.getId());

                employee.setActive(existing.isActive());
            } else {
                employee.setActive(true);
            }

            employeeService.saveEmployee(employee);

            redirectAttributes.addFlashAttribute(
                    "success", "Employee saved successfully");

            return "redirect:/employees";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

            return "employees/form";
        }
    }

    // Deactivates employees without removing their records
    @PostMapping("/deactivate/{id}")
    public String deactivateEmployee(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            employeeService.deactivateEmployee(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Employee deactivated successfully");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/employees";
    }

    // Restores an inactive employee
    @PostMapping("/activate/{id}")
    public String activateEmployee(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            employeeService.activateEmployee(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Employee activated successfully");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/employees";
    }
}