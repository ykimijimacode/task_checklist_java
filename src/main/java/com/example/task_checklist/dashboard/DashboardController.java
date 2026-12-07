package com.example.task_checklist.dashboard;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.task_checklist.auth.CustomUserDetails;
import com.example.task_checklist.dashboard.dto.DashboardView;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public String index(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {

        DashboardView dashboard = dashboardService.getDashboard(userDetails.getId());

        model.addAttribute("dashboard", dashboard);

        return "dashboard";
    }
}