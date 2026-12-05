package ie.dbs.drivehub.config;

import ie.dbs.drivehub.model.User;
import ie.dbs.drivehub.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class AccountStatusFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;

    public AccountStatusFilter(UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        // Checks the current status of authenticated accounts
        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {

            User user = userRepository
                    .findByEmailIgnoreCase(authentication.getName())
                    .orElse(null);

            boolean valid = user != null && user.isEnabled();

            // Checks whether the employee remains active
            if (valid && "EMPLOYEE".equals(user.getRole())) {

                valid = user.getEmployee() != null
                        && user.getEmployee().isActive();
            }

            // Checks whether the customer profile remains linked
            if (valid && "CUSTOMER".equals(user.getRole())) {

                valid = user.getCustomer() != null;
            }

            // Terminates sessions belonging to invalid accounts
            if (!valid) {

                new SecurityContextLogoutHandler()
                        .logout(request, response, authentication);

                response.sendRedirect(
                        request.getContextPath() + "/login?disabled");

                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}