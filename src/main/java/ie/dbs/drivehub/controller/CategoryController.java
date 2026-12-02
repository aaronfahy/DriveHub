package ie.dbs.drivehub.controller;

import ie.dbs.drivehub.model.Category;
import ie.dbs.drivehub.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // Displays all registered categories
    @GetMapping
    public String listCategories(Model model) {
        model.addAttribute("categories",
                categoryService.getAllCategories());

        return "categories/list";
    }

    // Opens the form for a new category
    @GetMapping("/new")
    public String newCategory(Model model) {
        model.addAttribute("category", new Category());

        return "categories/form";
    }

    // Loads an existing category for editing
    @GetMapping("/edit/{id}")
    public String editCategory(@PathVariable Long id,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("category",
                    categoryService.getCategoryById(id));

            return "categories/form";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());

            return "redirect:/categories";
        }
    }

    // Validates and saves category information
    @PostMapping("/save")
    public String saveCategory(
            @Valid @ModelAttribute("category") Category category,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "categories/form";
        }

        try {
            if (category.getId() != null) {
                categoryService.getCategoryById(category.getId());
            }

            categoryService.saveCategory(category);

            redirectAttributes.addFlashAttribute(
                    "success", "Category saved successfully");

            return "redirect:/categories";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());

            return "categories/form";
        }
    }

    // Prevents deletion through a simple GET request
    @PostMapping("/delete/{id}")
    public String deleteCategory(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            categoryService.deleteCategory(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Category deleted successfully");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/categories";
    }
}