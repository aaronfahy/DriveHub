package ie.dbs.drivehub.config;

import ie.dbs.drivehub.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {

        // Protects stored passwords using BCrypt
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            UserRepository userRepository) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // Allows public access to authentication pages and static files
                        .requestMatchers(
                                "/login",
                                "/register",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/error"
                        ).permitAll()

                        // Restricts administrative operations
                        .requestMatchers(
                                "/dashboard",
                                "/categories/**",
                                "/vehicles/**",
                                "/employees/**",
                                "/admin/**"
                        ).hasRole("ADMIN")

                        // Allows staff to manage customers and rentals
                        .requestMatchers(
                                "/customers/**",
                                "/rentals/**"
                        ).hasAnyRole("ADMIN", "EMPLOYEE")

                        // Restricts customer operations to customer accounts
                        .requestMatchers("/customer/**")
                        .hasRole("CUSTOMER")

                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error")
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )

                // Revalidates account status before granting access
                .addFilterBefore(
                        new AccountStatusFilter(userRepository),
                        AuthorizationFilter.class
                );

        return http.build();
    }
}