package com.example.bankcards.service;

import com.example.bankcards.dto.TransactionDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.TransactionException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransactionRepository;
import com.example.bankcards.service.impl.TransactionServiceImpl;
import com.example.bankcards.util.TransactionReferenceGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CardRepository cardRepository;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private Transaction testTransaction;
    private TransactionDto testTransactionDto;
    private Card testCard;

    @BeforeEach
    void setUp() {
        testCard = new Card();
        testCard.setId(1L);
        testCard.setCardNumber("4111111111111111");

        testTransaction = new Transaction();
        testTransaction.setId(1L);
        testTransaction.setAmount(BigDecimal.valueOf(100));
        testTransaction.setCurrency("RUB");
        testTransaction.setDescription("Test transaction");
        testTransaction.setCreatedAt(LocalDateTime.now());
        testTransaction.setCard(testCard);

        testTransactionDto = new TransactionDto();
        testTransactionDto.setId(1L);
        testTransactionDto.setAmount(BigDecimal.valueOf(100));
        testTransactionDto.setCurrency("RUB");
        testTransactionDto.setType("TRANSFER");
        testTransactionDto.setCardId(1L);
    }

    @Test
    void testGetAllTransactions() {
        when(transactionRepository.findAll()).thenReturn(List.of(testTransaction));

        List<TransactionDto> result = transactionService.getAllTransactions();

        assertEquals(1, result.size());
        assertEquals(testTransaction.getId(), result.get(0).getId());
        verify(transactionRepository, times(1)).findAll();
    }

    @Test
    void testGetTransactionById_Success() {
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(testTransaction));

        TransactionDto result = transactionService.getTransactionById(1L);

        assertNotNull(result);
        assertEquals(testTransaction.getId(), result.getId());
        verify(transactionRepository, times(1)).findById(1L);
    }

    @Test
    void testGetTransactionById_NotFound() {
        when(transactionRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(TransactionException.class, () -> transactionService.getTransactionById(1L));
        verify(transactionRepository, times(1)).findById(1L);
    }

    @Test
    void testCreateTransaction_Success() {
        try (MockedStatic<TransactionReferenceGenerator> mockGenerator = mockStatic(TransactionReferenceGenerator.class)) {
            mockGenerator.when(TransactionReferenceGenerator::generateReference).thenReturn("REF123456789");

            when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));
            when(transactionRepository.save(any(Transaction.class))).thenReturn(testTransaction);

            TransactionDto result = transactionService.createTransaction(testTransactionDto);

            assertNotNull(result);
            assertEquals(testTransaction.getId(), result.getId());
            verify(cardRepository, times(1)).findById(1L);
            verify(transactionRepository, times(1)).save(any(Transaction.class));
        }
    }

    @Test
    void testCreateTransaction_CardNotFound() {
        when(cardRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class, () -> transactionService.createTransaction(testTransactionDto));
        verify(cardRepository, times(1)).findById(1L);
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void testGetTransactionsByCardId_Success() {
        when(cardRepository.existsById(1L)).thenReturn(true);
        when(transactionRepository.findByCardId(1L)).thenReturn(List.of(testTransaction));

        List<TransactionDto> result = transactionService.getTransactionsByCardId(1L);

        assertEquals(1, result.size());
        assertEquals(testTransaction.getId(), result.get(0).getId());
        verify(cardRepository, times(1)).existsById(1L);
        verify(transactionRepository, times(1)).findByCardId(1L);
    }

    @Test
    void testGetTransactionsByCardId_CardNotFound() {
        when(cardRepository.existsById(1L)).thenReturn(false);

        assertThrows(CardNotFoundException.class, () -> transactionService.getTransactionsByCardId(1L));
        verify(cardRepository, times(1)).existsById(1L);
        verify(transactionRepository, never()).findByCardId(anyLong());
    }

    @Test
    void testGetTransactionsByUserId_Success() {
        when(transactionRepository.findByUserId(1L)).thenReturn(List.of(testTransaction));

        List<TransactionDto> result = transactionService.getTransactionsByUserId(1L);

        assertEquals(1, result.size());
        assertEquals(testTransaction.getId(), result.get(0).getId());
        verify(transactionRepository, times(1)).findByUserId(1L);
    }

    @Test
    void testDeleteTransaction_Success() {
        when(transactionRepository.existsById(1L)).thenReturn(true);

        transactionService.deleteTransaction(1L);

        verify(transactionRepository, times(1)).existsById(1L);
        verify(transactionRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteTransaction_NotFound() {
        when(transactionRepository.existsById(1L)).thenReturn(false);

        assertThrows(TransactionException.class, () -> transactionService.deleteTransaction(1L));
        verify(transactionRepository, times(1)).existsById(1L);
        verify(transactionRepository, never()).deleteById(anyLong());
    }
}