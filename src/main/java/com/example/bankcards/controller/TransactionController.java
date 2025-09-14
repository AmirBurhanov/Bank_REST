package com.example.bankcards.controller;

import com.example.bankcards.dto.TransactionDto;
import com.example.bankcards.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/transactions")
@Tag(name = "Transaction Management", description = "API для управления денежными переводами")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    @Operation(summary = "Получить историю транзакций", description = "Возвращает историю всех транзакций пользователя")
    public ResponseEntity<List<TransactionResponse>> getTransactionHistory(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long cardId) {

        List<TransactionDto> transactions;

        if (userId != null) {
            transactions = transactionService.getTransactionsByUserId(userId);
        } else if (cardId != null) {
            transactions = transactionService.getTransactionsByCardId(cardId);
        } else {
            transactions = transactionService.getAllTransactions();
        }

        List<TransactionResponse> response = transactions.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{transactionId}")
    @Operation(summary = "Получить транзакцию по ID", description = "Возвращает информацию о конкретной транзакции")
    public ResponseEntity<TransactionResponse> getTransactionById(@PathVariable Long transactionId) {
        TransactionDto transactionDto = transactionService.getTransactionById(transactionId);
        TransactionResponse response = convertToResponse(transactionDto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/transfer")
    @Operation(summary = "Создать перевод", description = "Выполняет денежный перевод между картами")
    public ResponseEntity<TransactionResponse> createTransfer(@RequestBody TransferRequest transferRequest) {
        TransactionDto transactionDto = new TransactionDto();
        transactionDto.setType("TRANSFER");
        transactionDto.setAmount(transferRequest.getAmount());
        transactionDto.setDescription(transferRequest.getDescription());
        // Здесь должна быть логика установки карт и пользователя
        // В реальном приложении нужно получить карты из репозитория

        TransactionDto createdTransaction = transactionService.createTransaction(transactionDto);
        TransactionResponse response = convertToResponse(createdTransaction);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/deposit")
    @Operation(summary = "Пополнить карту", description = "Пополняет баланс карты")
    public ResponseEntity<TransactionResponse> deposit(@RequestBody DepositRequest depositRequest) {
        TransactionDto transactionDto = new TransactionDto();
        transactionDto.setType("DEPOSIT");
        transactionDto.setAmount(depositRequest.getAmount());
        transactionDto.setCardId(depositRequest.getCardId());

        TransactionDto createdTransaction = transactionService.createTransaction(transactionDto);
        TransactionResponse response = convertToResponse(createdTransaction);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/withdraw")
    @Operation(summary = "Снять средства", description = "Снимает средства с карты")
    public ResponseEntity<TransactionResponse> withdraw(@RequestBody WithdrawRequest withdrawRequest) {
        TransactionDto transactionDto = new TransactionDto();
        transactionDto.setType("WITHDRAWAL");
        transactionDto.setAmount(withdrawRequest.getAmount());
        transactionDto.setCardId(withdrawRequest.getCardId());

        TransactionDto createdTransaction = transactionService.createTransaction(transactionDto);
        TransactionResponse response = convertToResponse(createdTransaction);
        return ResponseEntity.ok(response);
    }

    private TransactionResponse convertToResponse(TransactionDto dto) {
        if (dto == null) {
            return new TransactionResponse();
        }

        TransactionResponse response = new TransactionResponse();
        response.setId(dto.getId());
        response.setTransactionType(dto.getType());
        response.setAmount(dto.getAmount());
        response.setCurrency(dto.getCurrency());
        response.setStatus(dto.getStatus());
        response.setDescription(dto.getDescription());

        if (dto.getTransactionDate() != null) {
            response.setCreatedAt(dto.getTransactionDate().toString());
        }

        // Маскируем номера карт для безопасности
        response.setFromCardNumber(maskCardNumber("1234567812345678"));
        response.setToCardNumber(maskCardNumber("8765432187654321"));

        return response;
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 8) {
            return cardNumber;
        }
        String firstFour = cardNumber.substring(0, 4);
        String lastFour = cardNumber.substring(cardNumber.length() - 4);
        return firstFour + "****" + lastFour;
    }

    // DTO классы (остаются без изменений)
    public static class TransferRequest {
        private Long fromCardId;
        private Long toCardId;
        private BigDecimal amount;
        private String description;

        public Long getFromCardId() {
            return fromCardId;
        }

        public void setFromCardId(Long fromCardId) {
            this.fromCardId = fromCardId;
        }

        public Long getToCardId() {
            return toCardId;
        }

        public void setToCardId(Long toCardId) {
            this.toCardId = toCardId;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }

    public static class DepositRequest {
        private Long cardId;
        private BigDecimal amount;

        public Long getCardId() {
            return cardId;
        }

        public void setCardId(Long cardId) {
            this.cardId = cardId;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
    }

    public static class WithdrawRequest {
        private Long cardId;
        private BigDecimal amount;

        public Long getCardId() {
            return cardId;
        }

        public void setCardId(Long cardId) {
            this.cardId = cardId;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
    }

    public static class TransactionResponse {
        private Long id;
        private String transactionType;
        private BigDecimal amount;
        private String currency;
        private String status;
        private String description;
        private String createdAt;
        private String fromCardNumber;
        private String toCardNumber;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getTransactionType() {
            return transactionType;
        }

        public void setTransactionType(String transactionType) {
            this.transactionType = transactionType;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }

        public String getFromCardNumber() {
            return fromCardNumber;
        }

        public void setFromCardNumber(String fromCardNumber) {
            this.fromCardNumber = fromCardNumber;
        }

        public String getToCardNumber() {
            return toCardNumber;
        }

        public void setToCardNumber(String toCardNumber) {
            this.toCardNumber = toCardNumber;
        }
    }
}