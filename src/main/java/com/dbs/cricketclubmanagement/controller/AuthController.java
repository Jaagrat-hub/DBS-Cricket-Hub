
package com.dbs.cricketclubmanagement.controller;

import com.dbs.cricketclubmanagement.entity.PlayerRegistration;
import com.dbs.cricketclubmanagement.service.PlayerRegistrationService;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final PlayerRegistrationService registrationService;

    public AuthController(PlayerRegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("registration", new PlayerRegistration());
        return "register";
    }

    @PostMapping("/register")
    public String submitRegistration(
            @Valid @ModelAttribute("registration")
            PlayerRegistration registration,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            return "register";
        }

        try {
            registrationService.submitRegistration(registration);
            return "redirect:/registration-success";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
            return "register";
        }
    }

    @GetMapping("/registration-success")
    public String registrationSuccess() {
        return "registration-success";
    }
}
