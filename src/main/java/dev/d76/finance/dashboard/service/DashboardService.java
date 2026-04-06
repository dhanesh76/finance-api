package dev.d76.finance.dashboard.service;

import dev.d76.finance.dashboard.dto.CategorySummary;
import dev.d76.finance.dashboard.dto.MonthlySummary;
import dev.d76.finance.dashboard.dto.RecentRecord;
import dev.d76.finance.dashboard.dto.SummaryResponse;
import dev.d76.finance.dashboard.repository.DashboardRepository;
import dev.d76.finance.record.domain.model.RecordType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final DashboardRepository dashboardRepository;

    @Transactional(readOnly = true)
    public SummaryResponse getSummary() {
        BigDecimal income = dashboardRepository.sumByType(RecordType.INCOME);
        BigDecimal expense = dashboardRepository.sumByType(RecordType.EXPENSE);
        BigDecimal balance = income.subtract(expense);
        return new SummaryResponse(income, expense, balance);
    }

    @Transactional(readOnly = true)
    public List<CategorySummary> getCategoryTotals() {
        return dashboardRepository.categoryTotals();
    }

    @Transactional(readOnly = true)
    public List<MonthlySummary> getMonthlyTotals() {
        return dashboardRepository.monthlyTotals();
    }

    @Transactional(readOnly = true)
    public List<RecentRecord> getRecentRecords() {
        return dashboardRepository.recentRecords(PageRequest.of(0,5));
    }
}