package dev.d76.finance.record.controller;

import dev.d76.finance.record.dto.RecordResponse;
import dev.d76.finance.record.dto.request.CreateRecordRequest;
import dev.d76.finance.record.dto.request.UpdateRecordRequest;
import dev.d76.finance.record.repository.RecordFilterParams;
import dev.d76.finance.record.service.FinancialRecordService;
import dev.d76.finance.security.principal.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/records")
public class FinancialRecordController {

    private final FinancialRecordService service;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST')")
    @ResponseStatus(HttpStatus.CREATED)
    public RecordResponse create(
            @RequestBody @Valid CreateRecordRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return service.createRecord(request, principal);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST')")
    public Page<RecordResponse> findAll(
            RecordFilterParams filters,
            @PageableDefault(size = 20, sort = "date") Pageable pageable
    ) {
        return service.findAll(filters, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST')")
    public RecordResponse findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST')")
    public RecordResponse update(
            @PathVariable UUID id,
            @RequestBody @Valid UpdateRecordRequest request
    ) {
        return service.updateRecord(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.deleteRecord(id);
    }
}