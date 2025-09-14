package com.example.bankcards.dto;

import com.example.bankcards.entity.Transaction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionDto {
    private Long id;
    private BigDecimal amount;
    private String currency;
    private String type;
    private String reference;
    private LocalDateTime transactionDate;
    private Long cardId;
    private String status;
    private String description;

    // Метод для преобразования Entity в DTO
    public static TransactionDto fromEntity(Transaction transaction) {
        TransactionDto dto = new TransactionDto();
        dto.setId(transaction.getId());
        dto.setAmount(transaction.getAmount());
        dto.setCurrency(transaction.getCurrency());
        dto.setType(transaction.getType() != null ? transaction.getType().name() : null);
        dto.setReference(transaction.getReference());
        dto.setTransactionDate(transaction.getTransactionDate());
        dto.setStatus(transaction.getStatus() != null ? transaction.getStatus().name() : null);
        dto.setDescription(transaction.getDescription());

        if (transaction.getCard() != null) {
            dto.setCardId(transaction.getCard().getId());
        }
        return dto;
    }

    // Метод для преобразования DTO в Entity
    public Transaction toEntity() {
        Transaction transaction = new Transaction();
        transaction.setId(this.id);
        transaction.setAmount(this.amount);
        transaction.setCurrency(this.currency);
        if (this.type != null) {
            transaction.setType(Transaction.TransactionType.valueOf(this.type));
        }
        transaction.setReference(this.reference);
        transaction.setTransactionDate(this.transactionDate);
        if (this.status != null) {
            transaction.setStatus(Transaction.TransactionStatus.valueOf(this.status));
        }
        transaction.setDescription(this.description);
        // Card устанавливается отдельно через сервис
        return transaction;
    }
}