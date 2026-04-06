package dev.d76.finance.dashboard.controller;

import dev.d76.finance.dashboard.dto.CategorySummary;
import dev.d76.finance.dashboard.dto.MonthlySummary;
import dev.d76.finance.dashboard.dto.RecentRecord;
import dev.d76.finance.dashboard.dto.SummaryResponse;
import dev.d76.finance.dashboard.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST','VIEWER')")
    public SummaryResponse getSummary() {
        return dashboardService.getSummary();
    }

    @GetMapping("/category")
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST','VIEWER')")
    public List<CategorySummary> getCategoryTotals() {
        return dashboardService.getCategoryTotals();
    }

    @GetMapping("/monthly")
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST','VIEWER')")
    public List<MonthlySummary> getMonthlyTotals() {
        return dashboardService.getMonthlyTotals();
    }

    @GetMapping("/recent")
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST','VIEWER')")
    public List<RecentRecord> getRecentRecords() {
        return dashboardService.getRecentRecords();
    }
}