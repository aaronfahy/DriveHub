package ie.dbs.drivehub.service;

import ie.dbs.drivehub.model.Customer;
import ie.dbs.drivehub.repository.CustomerRepository;
import ie.dbs.drivehub.repository.RentalRepository;
import ie.dbs.drivehub.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;

    public CustomerService(CustomerRepository customerRepository,
                           RentalRepository rentalRepository,
                           UserRepository userRepository) {
        this.customerRepository = customerRepository;
        this.rentalRepository = rentalRepository;
        this.userRepository = userRepository;
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer not found"));
    }

    public Customer saveCustomer(Customer customer) {

        customer.setEmail(customer.getEmail()
                .trim().toLowerCase(Locale.ROOT));

        customer.setDrivingLicence(customer.getDrivingLicence()
                .trim().toUpperCase(Locale.ROOT));

        // Prevents duplicate customer email addresses
        boolean duplicateEmail = customerRepository.findAll()
                .stream()
                .anyMatch(existing ->
                        existing.getEmail().equalsIgnoreCase(customer.getEmail())
                                && !existing.getId().equals(customer.getId()));

        if (duplicateEmail) {
            throw new IllegalArgumentException(
                    "Email address already registered");
        }

        // Ensures each driving licence belongs to one customer
        boolean duplicateLicence = customerRepository.findAll()
                .stream()
                .anyMatch(existing ->
                        existing.getDrivingLicence()
                                .equalsIgnoreCase(customer.getDrivingLicence())
                                && !existing.getId().equals(customer.getId()));

        if (duplicateLicence) {
            throw new IllegalArgumentException(
                    "Driving licence already registered");
        }

        if (customer.getId() != null) {
            Customer existing = getCustomerById(customer.getId());

            // Protects the login email of registered accounts
            if (userRepository.findByCustomerId(customer.getId()).isPresent()
                    && !existing.getEmail().equalsIgnoreCase(customer.getEmail())) {

                throw new IllegalArgumentException(
                        "Cannot change the email of a linked account");
            }
        }

        return customerRepository.save(customer);
    }

    public void deleteCustomer(Long id) {

        Customer customer = getCustomerById(id);

        // Preserves existing rental records
        if (rentalRepository.existsByCustomerId(id)) {
            throw new IllegalArgumentException(
                    "Cannot delete a customer with rental history");
        }

        // Protects customers associated with login accounts
        if (userRepository.findByCustomerId(id).isPresent()) {
            throw new IllegalArgumentException(
                    "Cannot delete a customer with a registered account");
        }

        customerRepository.delete(customer);
    }
}