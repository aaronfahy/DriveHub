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

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        // Retrieves the account using its registered email
        User user = userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        boolean enabled = user.isEnabled();

        // Prevents inactive employees from signing in
        if ("EMPLOYEE".equals(user.getRole())) {

            enabled = enabled
                    && user.getEmployee() != null
                    && user.getEmployee().isActive();
        }

        // Converts the stored account into a Spring Security user
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole())
                .disabled(!enabled)
                .build();
    }
}