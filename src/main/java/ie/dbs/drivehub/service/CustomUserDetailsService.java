package ie.dbs.drivehub.service;

import ie.dbs.drivehub.model.User;
import ie.dbs.drivehub.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    // Loads the account using its registered email address
    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User user = userRepository
                .findByEmailIgnoreCase(email.trim())
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        boolean enabled = user.isEnabled();

        // Prevents inactive employees from accessing the system
        if ("EMPLOYEE".equals(user.getRole())) {

            enabled = enabled
                    && user.getEmployee() != null
                    && user.getEmployee().isActive();
        }

        // Requires customer accounts to have a valid customer profile
        if ("CUSTOMER".equals(user.getRole())) {

            enabled = enabled
                    && user.getCustomer() != null;
        }

        // Builds the authenticated user with the assigned role
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole())
                .disabled(!enabled)
                .build();
    }
}