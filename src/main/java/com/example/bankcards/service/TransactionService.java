package com.example.bankcards.service;

import com.example.bankcards.dto.TransactionDto;
import com.example.bankcards.exception.TransactionException;
import jakarta.transaction.Transactional;

import java.util.List;

public interface TransactionService {
    List<TransactionDto> getAllTransactions();
    TransactionDto getTransactionById(Long id);
    @Transactional
    TransactionDto createTransaction(TransactionDto transactionDto) throws TransactionException;

    void deleteTransaction(Long id);
    List<TransactionDto> getTransactionsByCardId(Long cardId);
    List<TransactionDto> getTransactionsByUserId(Long userId);
}