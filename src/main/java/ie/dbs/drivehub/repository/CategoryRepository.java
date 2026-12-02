package ie.dbs.drivehub.repository;

import ie.dbs.drivehub.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    // Checks whether a category name already exists
    boolean existsByNameIgnoreCase(String name);
}