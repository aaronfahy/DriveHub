package ie.dbs.drivehub.service;

import ie.dbs.drivehub.model.Employee;
import ie.dbs.drivehub.model.User;
import ie.dbs.drivehub.repository.EmployeeRepository;
import ie.dbs.drivehub.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeAccountService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeAccountService(
            EmployeeRepository employeeRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void createAccount(Long employeeId, String password) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee not found"));

        // Only active employees can receive an account
        if (!employee.isActive()) {
            throw new IllegalArgumentException("Employee is inactive");
        }

        // Prevents multiple accounts for the same employee
        if (userRepository.findByEmployeeId(employeeId).isPresent()) {
            throw new IllegalArgumentException("Employee already has an account");
        }

        if (userRepository.existsByEmailIgnoreCase(employee.getEmail())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        // Enforces password length and BCrypt input limits
        if (password == null || password.isBlank()
                || password.length() < 8
                || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters and no more than 72 bytes");
        }

        User user = new User();

        user.setEmail(employee.getEmail());
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("EMPLOYEE");
        user.setEnabled(true);
        user.setEmployee(employee);

        userRepository.save(user);
    }
}