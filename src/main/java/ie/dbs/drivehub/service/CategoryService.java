package ie.dbs.drivehub.service;

import ie.dbs.drivehub.model.Category;
import ie.dbs.drivehub.repository.CategoryRepository;
import ie.dbs.drivehub.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final VehicleRepository vehicleRepository;

    public CategoryService(CategoryRepository categoryRepository,
                           VehicleRepository vehicleRepository) {
        this.categoryRepository = categoryRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found"));
    }

    public Category saveCategory(Category category) {

        category.setName(category.getName().trim());

        // Prevents duplicate names when creating or editing categories
        boolean duplicate = categoryRepository.findAll()
                .stream()
                .anyMatch(existing ->
                        existing.getName().equalsIgnoreCase(category.getName())
                                && !existing.getId().equals(category.getId()));

        if (duplicate) {
            throw new IllegalArgumentException("Category already exists");
        }

        return categoryRepository.save(category);
    }

    public void deleteCategory(Long id) {

        // Protects categories associated with existing vehicles
        if (vehicleRepository.existsByCategoryId(id)) {
            throw new IllegalArgumentException(
                    "Cannot delete a category with registered vehicles");
        }

        categoryRepository.delete(getCategoryById(id));
    }
}