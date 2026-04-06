package dev.d76.finance.record.repository;

import dev.d76.finance.record.domain.model.FinancialRecord;
import dev.d76.finance.record.domain.valueobject.RecordId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface FinancialRecordRepository extends
        JpaRepository<FinancialRecord, RecordId>,
        JpaSpecificationExecutor<FinancialRecord> {

    Optional<FinancialRecord> findByRecordId(RecordId recordId);
}