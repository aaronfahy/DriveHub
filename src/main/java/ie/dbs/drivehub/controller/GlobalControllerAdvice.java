package ie.dbs.drivehub.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {

    @ModelAttribute("loggedUser")
    public String loggedUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication != null
                ? authentication.getName()
                : "";
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        // Identifies administrative accounts for navigation controls
        return authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(role ->
                        role.getAuthority().equals("ROLE_ADMIN"));
    }

    @ModelAttribute("isEmployee")
    public boolean isEmployee() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(role ->
                        role.getAuthority().equals("ROLE_EMPLOYEE"));
    }
}