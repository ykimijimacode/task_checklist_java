package com.example.task_checklist.auth;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login(HttpSession session, Model model, Authentication authentication) {


        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/dashboard";
        }

        model.addAttribute("loginError", session.getAttribute("loginError"));

        model.addAttribute("loginEmail", session.getAttribute("loginEmail"));

        session.removeAttribute("loginError");
        session.removeAttribute("loginEmail");

        return "login";
    }
}