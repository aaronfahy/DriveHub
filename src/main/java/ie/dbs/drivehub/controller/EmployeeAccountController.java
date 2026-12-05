package ie.dbs.drivehub.controller;

import ie.dbs.drivehub.service.EmployeeAccountService;
import ie.dbs.drivehub.service.EmployeeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/employee-accounts")
public class EmployeeAccountController {

    private final EmployeeAccountService accountService;
    private final EmployeeService employeeService;

    public EmployeeAccountController(
            EmployeeAccountService accountService,
            EmployeeService employeeService) {

        this.accountService = accountService;
        this.employeeService = employeeService;
    }

    @GetMapping("/new/{id}")
    public String newAccount(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            model.addAttribute(
                    "employee",
                    employeeService.getEmployeeById(id));

            return "employees/account";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/employees";
        }
    }

    @PostMapping("/save")
    public String saveAccount(
            @RequestParam Long employeeId,
            @RequestParam String password,
            RedirectAttributes redirectAttributes) {

        try {

            accountService.createAccount(employeeId, password);

            redirectAttributes.addFlashAttribute(
                    "success", "Employee account created successfully");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/employees";
    }
}