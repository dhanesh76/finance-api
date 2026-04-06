package dev.d76.finance.record.domain.model;

import dev.d76.finance.record.domain.valueobject.Money;
import dev.d76.finance.record.domain.valueobject.RecordId;
import dev.d76.finance.record.exception.RecordErrorCode;
import dev.d76.finance.user.domain.valueobject.UserId;
import dev.d76.spring.exception.BusinessException;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "financial_records")

//soft delete
@SQLRestriction("deleted_at IS NULL")
public class FinancialRecord {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "record_id"))
    private RecordId recordId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "user_id", nullable = false))
    private UserId userId;

    @Embedded
    @AttributeOverride(name = "value",
            column = @Column(name = "amount", nullable = false, precision = 19, scale = 4))
    private Money amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private RecordType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private Category category;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "notes")
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected FinancialRecord() {
    }

    private FinancialRecord(UserId userId, Money amount, RecordType type,
                            Category category, LocalDate date, String notes) {

        guardValidDate(date);
        guardNotesLength(notes);

        this.recordId = new RecordId();
        this.userId = userId;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.date = date;
        this.notes = notes;
        this.createdAt = Instant.now();
        this.deletedAt = null;
    }

    public static FinancialRecord create(UUID userId, Money amount, RecordType type,
                                         Category category, LocalDate date, String notes) {
        return new FinancialRecord(new UserId(userId), amount, type, category, date, notes);
    }

    public void update(Money amount, RecordType type,
                       Category category, LocalDate date, String notes) {

        guardValidDate(date);
        guardNotesLength(notes);
        guardNotDeleted();

        this.amount = amount;
        this.type = type;
        this.category = category;
        this.date = date;
        this.notes = notes;
    }

    public void softDelete() {
        guardNotDeleted();
        this.deletedAt = Instant.now();
    }

    public UUID getUserId() {
        return userId.value();
    }

    public UUID getRecordId() {
        return recordId.value();
    }

    private void guardNotDeleted() {
        if (deletedAt != null) {
            throw new BusinessException(RecordErrorCode.RECORD_ALREADY_DELETED);
        }
    }

    private void guardValidDate(LocalDate date) {
        if (date == null || date.isAfter(LocalDate.now())) {
            throw new BusinessException(RecordErrorCode.INVALID_DATE);
        }
    }

    private void guardNotesLength(String notes) {
        if (notes != null && notes.length() > 255) {
            throw new BusinessException(RecordErrorCode.NOTES_TOO_LONG);
        }
    }

    public Money getAmount() {
        return amount;
    }

    public RecordType getType() {
        return type;
    }

    public Category getCategory() {
        return category;
    }

    public String getNotes() {
        return notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public LocalDate getDate() {
        return date;
    }
}