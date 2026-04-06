package dev.d76.finance.dashboard.repository;

import dev.d76.finance.dashboard.dto.CategorySummary;
import dev.d76.finance.dashboard.dto.MonthlySummary;
import dev.d76.finance.dashboard.dto.RecentRecord;
import dev.d76.finance.record.domain.model.FinancialRecord;
import dev.d76.finance.record.domain.model.RecordType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface DashboardRepository extends JpaRepository<FinancialRecord, UUID> {

    @Query("SELECT COALESCE(SUM(r.amount.value), 0) FROM FinancialRecord r WHERE r.type = :type")
    BigDecimal sumByType(RecordType type);

    @Query("""
        SELECT new dev.d76.finance.dashboard.dto.CategorySummary(r.category, SUM(r.amount.value))
        FROM FinancialRecord r
        GROUP BY r.category
        ORDER BY SUM(r.amount.value) DESC
    """)
    List<CategorySummary> categoryTotals();

    @Query(value = """
        SELECT
            TO_CHAR(date, 'YYYY-MM')                                              AS month,
            SUM(CASE WHEN type = 'INCOME'  THEN amount ELSE 0 END)                AS income,
            SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END)                AS expense
        FROM financial_records
        WHERE deleted_at IS NULL
        GROUP BY TO_CHAR(date, 'YYYY-MM')
        ORDER BY TO_CHAR(date, 'YYYY-MM') DESC
        """, nativeQuery = true)
    List<MonthlySummary> monthlyTotals();

    @Query("""
        SELECT new dev.d76.finance.dashboard.dto.RecentRecord(
            r.recordId.value, r.amount.value, r.type, r.category, r.date, r.notes
        )
        FROM FinancialRecord r
        ORDER BY r.date DESC
    """)
    List<RecentRecord> recentRecords(org.springframework.data.domain.Pageable pageable);
}