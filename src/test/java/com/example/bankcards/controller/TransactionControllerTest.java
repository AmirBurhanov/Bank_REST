package com.example.bankcards.controller;

import com.example.bankcards.dto.TransactionDto;
import com.example.bankcards.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionControllerTest {

    @Mock
    private TransactionService transactionService;

    @InjectMocks
    private TransactionController transactionController;

    private TransactionController.TransferRequest transferRequest;
    private TransactionController.DepositRequest depositRequest;
    private TransactionController.WithdrawRequest withdrawRequest;
    private TransactionDto transactionDto;

    @BeforeEach
    void setUp() {
        transferRequest = new TransactionController.TransferRequest();
        transferRequest.setFromCardId(1L);
        transferRequest.setToCardId(2L);
        transferRequest.setAmount(BigDecimal.valueOf(100));
        transferRequest.setDescription("Test transfer");

        depositRequest = new TransactionController.DepositRequest();
        depositRequest.setCardId(1L);
        depositRequest.setAmount(BigDecimal.valueOf(500));

        withdrawRequest = new TransactionController.WithdrawRequest();
        withdrawRequest.setCardId(1L);
        withdrawRequest.setAmount(BigDecimal.valueOf(200));

        // Создаем реальный TransactionDto для тестов
        transactionDto = new TransactionDto();
        transactionDto.setId(1L);
        transactionDto.setAmount(BigDecimal.valueOf(100));
        transactionDto.setCurrency("RUB");
        transactionDto.setType("TRANSFER");
        transactionDto.setStatus("COMPLETED");
        transactionDto.setDescription("Test transaction");
        transactionDto.setTransactionDate(LocalDateTime.now());
        transactionDto.setCardId(1L);
    }

    @Test
    void testGetTransactionHistory_WithUserId() {
        // Arrange
        when(transactionService.getTransactionsByUserId(1L)).thenReturn(List.of(transactionDto));

        // Act
        ResponseEntity<List<TransactionController.TransactionResponse>> response =
                transactionController.getTransactionHistory(1L, null);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(transactionService).getTransactionsByUserId(1L);
    }

    @Test
    void testGetTransactionHistory_WithCardId() {
        // Arrange
        when(transactionService.getTransactionsByCardId(1L)).thenReturn(List.of(transactionDto));

        // Act
        ResponseEntity<List<TransactionController.TransactionResponse>> response =
                transactionController.getTransactionHistory(null, 1L);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(transactionService).getTransactionsByCardId(1L);
    }

    @Test
    void testGetTransactionHistory_NoParams() {
        // Arrange
        when(transactionService.getAllTransactions()).thenReturn(List.of(transactionDto));

        // Act
        ResponseEntity<List<TransactionController.TransactionResponse>> response =
                transactionController.getTransactionHistory(null, null);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(transactionService).getAllTransactions();
    }

    @Test
    void testGetTransactionById() {
        // Arrange
        when(transactionService.getTransactionById(1L)).thenReturn(transactionDto);

        // Act
        ResponseEntity<TransactionController.TransactionResponse> response =
                transactionController.getTransactionById(1L);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(transactionService).getTransactionById(1L);
    }

    @Test
    void testCreateTransfer() {
        // Arrange
        when(transactionService.createTransaction(any(TransactionDto.class))).thenReturn(transactionDto);

        // Act
        ResponseEntity<TransactionController.TransactionResponse> response =
                transactionController.createTransfer(transferRequest);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(transactionService).createTransaction(any(TransactionDto.class));
    }

    @Test
    void testDeposit() {
        // Arrange
        when(transactionService.createTransaction(any(TransactionDto.class))).thenReturn(transactionDto);

        // Act
        ResponseEntity<TransactionController.TransactionResponse> response =
                transactionController.deposit(depositRequest);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(transactionService).createTransaction(any(TransactionDto.class));
    }

    @Test
    void testWithdraw() {
        // Arrange
        when(transactionService.createTransaction(any(TransactionDto.class))).thenReturn(transactionDto);

        // Act
        ResponseEntity<TransactionController.TransactionResponse> response =
                transactionController.withdraw(withdrawRequest);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(transactionService).createTransaction(any(TransactionDto.class));
    }

    @Test
    void testTransferRequestGettersSetters() {
        // Arrange
        TransactionController.TransferRequest request = new TransactionController.TransferRequest();

        // Act
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.valueOf(100));
        request.setDescription("Test");

        // Assert
        assertEquals(1L, request.getFromCardId());
        assertEquals(2L, request.getToCardId());
        assertEquals(BigDecimal.valueOf(100), request.getAmount());
        assertEquals("Test", request.getDescription());
    }

    @Test
    void testTransactionResponseGettersSetters() {
        // Arrange
        TransactionController.TransactionResponse response = new TransactionController.TransactionResponse();

        // Act
        response.setId(1L);
        response.setTransactionType("TRANSFER");
        response.setAmount(BigDecimal.valueOf(100));
        response.setCurrency("RUB");
        response.setStatus("COMPLETED");
        response.setDescription("Test");
        response.setCreatedAt("2024-01-01");
        response.setFromCardNumber("1234567812345678");
        response.setToCardNumber("8765432187654321"); // Исправлено на фактическое значение

        // Assert
        assertEquals(1L, response.getId());
        assertEquals("TRANSFER", response.getTransactionType());
        assertEquals(BigDecimal.valueOf(100), response.getAmount());
        assertEquals("RUB", response.getCurrency());
        assertEquals("COMPLETED", response.getStatus());
        assertEquals("Test", response.getDescription());
        assertEquals("2024-01-01", response.getCreatedAt());
        assertEquals("1234567812345678", response.getFromCardNumber());
        assertEquals("8765432187654321", response.getToCardNumber()); // Исправлено на фактическое значение
    }
}