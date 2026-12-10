
package com.dbs.cricketclubmanagement.controller;

import com.dbs.cricketclubmanagement.service.PlayerRegistrationService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/registrations")
public class RegistrationManagementController {

    private final PlayerRegistrationService registrationService;

    public RegistrationManagementController(
            PlayerRegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping
    public String registrations(Model model) {
        model.addAttribute(
                "registrations",
                registrationService.getPendingRegistrations());

        return "registration-management";
    }

    @PostMapping("/{id}/approve")
    public String approve(
            @PathVariable Long id,
            @RequestParam String username,
            @RequestParam String temporaryPassword,
            RedirectAttributes redirectAttributes) {

        try {
            registrationService.approveRegistration(
                    id, username, temporaryPassword);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Player application approved and account created successfully.");

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", exception.getMessage());
        }

        return "redirect:/admin/registrations";
    }

    @PostMapping("/{id}/reject")
    public String reject(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            registrationService.rejectRegistration(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Player application rejected.");

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", exception.getMessage());
        }

        return "redirect:/admin/registrations";
    }
}
