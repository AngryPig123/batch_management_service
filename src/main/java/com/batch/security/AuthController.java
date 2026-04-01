package com.batch.security;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.security.Principal;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String login(Principal principal, Model model) {
        if (principal != null) {
            return "redirect:/";
        }
        model.addAttribute("sampleAccounts", java.util.List.of(
                "admin / admin123",
                "dev / dev123",
                "guest / guest123"
        ));
        return "auth/login";
    }
}
