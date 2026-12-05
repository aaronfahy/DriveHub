package ie.dbs.drivehub.service;

import ie.dbs.drivehub.model.Customer;
import ie.dbs.drivehub.model.User;
import ie.dbs.drivehub.repository.CustomerRepository;
import ie.dbs.drivehub.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Locale;

@Service
public class CustomerRegistrationService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerRegistrationService(
            CustomerRepository customerRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registerCustomer(
            Customer customer,
            String password,
            String confirmPassword) {

        String email = customer.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        String drivingLicence = customer.getDrivingLicence()
                .trim()
                .toUpperCase(Locale.ROOT);

        // Prevents duplicate accounts and customer records
        if (userRepository.existsByEmailIgnoreCase(email)
                || customerRepository.existsByEmailIgnoreCase(email)) {

            throw new IllegalArgumentException(
                    "This email address is already registered");
        }

        // Ensures each driving licence belongs to one customer
        if (customerRepository
                .existsByDrivingLicenceIgnoreCase(drivingLicence)) {

            throw new IllegalArgumentException(
                    "This driving licence is already registered");
        }

        // Requires a valid driving licence
        if (customer.getLicenceExpiryDate() == null
                || customer.getLicenceExpiryDate()
                .isBefore(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Your driving licence must be valid");
        }

        // Validates password length and BCrypt limits
        if (password == null
                || password.isBlank()
                || password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters and no more than 72 bytes");
        }

        if (!password.equals(confirmPassword)) {

            throw new IllegalArgumentException(
                    "Passwords do not match");
        }

        // Normalises customer information before saving
        customer.setId(null);
        customer.setFullName(customer.getFullName().trim());
        customer.setEmail(email);
        customer.setDrivingLicence(drivingLicence);

        Customer savedCustomer =
                customerRepository.save(customer);

        // Creates a customer account with an encrypted password
        User user = new User();

        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("CUSTOMER");
        user.setEnabled(true);
        user.setCustomer(savedCustomer);

        userRepository.save(user);
    }
}