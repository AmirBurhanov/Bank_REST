package com.example.bankcards.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status = TransactionStatus.PENDING;

    @Column
    private String description;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_card_id")
    private Card fromCard;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_card_id")
    private Card toCard;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Добавляем методы для совместимости с DTO
    public String getReference() {
        return "TXN" + id; // или генерируем как-то иначе
    }

    public void setReference(String reference) {
        // Можно парсить ID из reference или игнорировать
    }

    public LocalDateTime getTransactionDate() {
        return createdAt;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.createdAt = transactionDate;
    }

    public Card getCard() {
        return fromCard != null ? fromCard : toCard;
    }

    public void setCard(Card card) {
        if (type == TransactionType.TRANSFER) {
            if (fromCard == null) {
                fromCard = card;
            } else if (toCard == null) {
                toCard = card;
            }
        } else if (type == TransactionType.DEPOSIT) {
            toCard = card;
        } else if (type == TransactionType.WITHDRAWAL) {
            fromCard = card;
        }
    }

    public enum TransactionType {
        TRANSFER, DEPOSIT, WITHDRAWAL
    }

    public enum TransactionStatus {
        PENDING, COMPLETED, FAILED, CANCELLED
    }
}