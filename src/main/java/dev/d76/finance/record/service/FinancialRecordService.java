package dev.d76.finance.record.service;

import dev.d76.finance.record.domain.model.FinancialRecord;
import dev.d76.finance.record.domain.valueobject.Money;
import dev.d76.finance.record.domain.valueobject.RecordId;
import dev.d76.finance.record.dto.RecordResponse;
import dev.d76.finance.record.dto.request.CreateRecordRequest;
import dev.d76.finance.record.dto.request.UpdateRecordRequest;
import dev.d76.finance.record.exception.RecordErrorCode;
import dev.d76.finance.record.repository.FinancialRecordRepository;
import dev.d76.finance.record.repository.RecordFilterParams;
import dev.d76.finance.record.repository.RecordSpecification;
import dev.d76.finance.security.principal.UserPrincipal;
import dev.d76.spring.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FinancialRecordService {

    private final FinancialRecordRepository recordRepository;

    @Transactional
    public RecordResponse createRecord(CreateRecordRequest request, UserPrincipal principal) {
        var record = FinancialRecord.create(
                principal.getUserId(),
                new Money(request.amount()),
                request.type(),
                request.category(),
                request.date(),
                request.notes()
        );
        return RecordResponse.from(recordRepository.save(record));
    }

    @Transactional
    public RecordResponse updateRecord(UUID recordId, UpdateRecordRequest request) {
        var record = loadRecord(new RecordId(recordId));

        record.update(
                new Money(request.amount()),
                request.type(),
                request.category(),
                request.date(),
                request.notes()
        );

        return RecordResponse.from(record);
    }

    @Transactional
    public void deleteRecord(UUID recordId) {
        var record = loadRecord(new RecordId(recordId));
        record.softDelete();
    }

    @Transactional(readOnly = true)
    public RecordResponse findById(UUID id) {
        return RecordResponse.from(loadRecord(new RecordId(id)));
    }

    @Transactional(readOnly = true)
    public Page<RecordResponse> findAll(RecordFilterParams filters, Pageable pageable) {
        Specification<FinancialRecord> spec = RecordSpecification.from(filters);
        return recordRepository.findAll(spec, pageable)
                .map(RecordResponse::from);
    }

    private FinancialRecord loadRecord(RecordId recordId) {
        return recordRepository.findByRecordId(recordId)
                .orElseThrow(() -> new BusinessException(RecordErrorCode.RECORD_NOT_FOUND));
    }
}