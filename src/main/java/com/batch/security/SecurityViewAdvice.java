package com.batch.security;

import java.security.Principal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class SecurityViewAdvice {

    @ModelAttribute("loggedIn")
    public boolean loggedIn(Principal principal) {
        return principal != null;
    }

    @ModelAttribute("profileName")
    public String profileName(Authentication authentication) {
        return authentication != null ? authentication.getName() : "Guest";
    }

    @ModelAttribute("roleName")
    public String roleName(Authentication authentication) {
        if (authentication == null) {
            return "ANONYMOUS";
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("ROLE_GUEST")
                .replace("ROLE_", "");
    }
}
