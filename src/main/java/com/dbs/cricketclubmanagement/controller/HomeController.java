
package com.dbs.cricketclubmanagement.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        boolean isCoach = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_COACH"));

        boolean isPlayer = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_PLAYER"));

        if (isAdmin) {
            return "redirect:/admin/dashboard";
        }

        if (isCoach) {
            return "redirect:/coach/dashboard";
        }

        if (isPlayer) {
            return "redirect:/player/dashboard";
        }

        return "redirect:/access-denied";
    }
}
