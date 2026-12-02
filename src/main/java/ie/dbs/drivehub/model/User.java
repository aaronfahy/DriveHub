package ie.dbs.drivehub.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Email is used as the unique login identifier
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email address")
    @Size(max = 120)
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    // Stores the encoded password instead of plain text
    @NotBlank
    @Column(nullable = false)
    private String password;

    // Determines which features the account can access
    @NotBlank
    @Pattern(regexp = "ADMIN|EMPLOYEE|CUSTOMER")
    @Column(nullable = false, length = 20)
    private String role;

    @Column(nullable = false)
    private boolean enabled = true;

    // Links customer accounts to their personal records
    @OneToOne
    @JoinColumn(name = "customer_id", unique = true)
    private Customer customer;

    // Links employee accounts to their professional records
    @OneToOne
    @JoinColumn(name = "employee_id", unique = true)
    private Employee employee;

    public User() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }
}