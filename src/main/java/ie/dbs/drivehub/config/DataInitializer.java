package ie.dbs.drivehub.config;

import ie.dbs.drivehub.model.User;
import ie.dbs.drivehub.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger =
            LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;

    public DataInitializer(UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        String adminEmail = "admin@drivehub.ie";

        // Prevents duplicate administrator accounts
        if (userRepository.existsByEmailIgnoreCase(adminEmail)) {
            return;
        }

        // Requires a configured password before creating the account
        if (adminPassword.isBlank()) {

            logger.warn("ADMIN_PASSWORD is not configured");
            return;
        }

        User admin = new User();

        admin.setEmail(adminEmail);

        // Stores the password as a BCrypt hash
        admin.setPassword(passwordEncoder.encode(adminPassword));

        admin.setRole("ADMIN");
        admin.setEnabled(true);

        userRepository.save(admin);

        logger.info("Administrator account created successfully");
    }
}