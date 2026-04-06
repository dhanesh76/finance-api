package dev.d76.finance.record.repository;

import dev.d76.finance.record.domain.model.FinancialRecord;
import dev.d76.finance.record.domain.model.Category;
import dev.d76.finance.record.domain.model.RecordType;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RecordSpecification {

    public static Specification<FinancialRecord> from(RecordFilterParams params){
        return Specification
                .where(hasCategory(params.category()))
                .and(hasType(params.type()))
                .and(dateAfter(params.from()))
                .and(dateBefore(params.to()))
                .and(amountGreaterThan(params.minAmount()))
                .and(amountLessThan(params.maxAmount()));
    }

    public static Specification<FinancialRecord> hasCategory(Category category) {
        return (root, query, cb) ->
                category == null ? null : cb.equal(root.get("category"), category);
    }

    public static Specification<FinancialRecord> hasType(RecordType type) {
        return (root, query, cb) ->
                type == null ? null : cb.equal(root.get("type"), type);
    }

    public static Specification<FinancialRecord> dateAfter(LocalDate from) {
        return (root, query, cb) ->
                from == null ? null : cb.greaterThanOrEqualTo(root.get("date"), from);
    }

    public static Specification<FinancialRecord> dateBefore(LocalDate to) {
        return (root, query, cb) ->
                to == null ? null : cb.lessThanOrEqualTo(root.get("date"), to);
    }

    public static Specification<FinancialRecord> amountGreaterThan(BigDecimal min) {
        return (root, query, cb) ->
                min == null ? null :
                        cb.greaterThanOrEqualTo(root.get("amount").get("value"), min);
    }

    public static Specification<FinancialRecord> amountLessThan(BigDecimal max) {
        return (root, query, cb) ->
                max == null ? null :
                        cb.lessThanOrEqualTo(root.get("amount").get("value"), max);
    }
}