package ie.dbs.drivehub.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Brand is required")
    @Size(max = 60)
    @Column(nullable = false, length = 60)
    private String brand;

    @NotBlank(message = "Model is required")
    @Size(max = 60)
    @Column(nullable = false, length = 60)
    private String model;

    // Each vehicle must have a unique registration number
    @NotBlank(message = "Registration number is required")
    @Size(max = 20)
    @Column(nullable = false, unique = true, length = 20)
    private String registrationNumber;

    @NotNull(message = "Year is required")
    @Min(value = 1900, message = "Invalid vehicle year")
    @Column(nullable = false)
    private Integer year;

    @NotNull(message = "Mileage is required")
    @Min(value = 0, message = "Mileage cannot be negative")
    @Column(nullable = false)
    private Integer mileage;

    // BigDecimal ensures accurate monetary calculations
    @NotNull(message = "Daily rate is required")
    @DecimalMin(value = "0.01", message = "Daily rate must be positive")
    @Digits(integer = 8, fraction = 2)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal dailyRate;

    // New vehicles are available by default
    @NotBlank
    @Pattern(regexp = "AVAILABLE|RENTED|MAINTENANCE")
    @Column(nullable = false, length = 20)
    private String status = "AVAILABLE";

    // Stores the path to the vehicle image
    @Size(max = 255)
    @Column(length = 255)
    private String imageUrl;

    // Multiple vehicles can belong to the same category
    @NotNull(message = "Category is required")
    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    public Vehicle() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Integer getMileage() {
        return mileage;
    }

    public void setMileage(Integer mileage) {
        this.mileage = mileage;
    }

    public BigDecimal getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(BigDecimal dailyRate) {
        this.dailyRate = dailyRate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
}