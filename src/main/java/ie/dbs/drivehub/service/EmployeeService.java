package ie.dbs.drivehub.service;

import ie.dbs.drivehub.model.Employee;
import ie.dbs.drivehub.repository.EmployeeRepository;
import ie.dbs.drivehub.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;

    public EmployeeService(EmployeeRepository employeeRepository,
                           UserRepository userRepository) {
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee not found"));
    }

    public Employee saveEmployee(Employee employee) {

        employee.setFullName(employee.getFullName().trim());

        employee.setEmail(employee.getEmail()
                .trim().toLowerCase(Locale.ROOT));

        // Prevents duplicate employee email addresses
        boolean duplicateEmail = employeeRepository.findAll()
                .stream()
                .anyMatch(existing ->
                        existing.getEmail().equalsIgnoreCase(employee.getEmail())
                                && !existing.getId().equals(employee.getId()));

        if (duplicateEmail) {
            throw new IllegalArgumentException(
                    "Employee email already registered");
        }

        if (employee.getId() != null) {

            Employee existing = getEmployeeById(employee.getId());

            // Protects account information
            if (userRepository.findByEmployeeId(employee.getId()).isPresent()
                    && !existing.getEmail().equalsIgnoreCase(employee.getEmail())) {

                throw new IllegalArgumentException(
                        "Cannot change the email of a linked account");
            }
        }

        return employeeRepository.save(employee);
    }

    public void deactivateEmployee(Long id) {

        Employee employee = getEmployeeById(id);

        // Preserves employee records and rental history
        employee.setActive(false);

        employeeRepository.save(employee);
    }

    public void activateEmployee(Long id) {

        Employee employee = getEmployeeById(id);

        employee.setActive(true);

        employeeRepository.save(employee);
    }
}