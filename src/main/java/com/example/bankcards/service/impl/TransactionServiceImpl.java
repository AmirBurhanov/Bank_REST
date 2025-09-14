package com.example.bankcards.service.impl;

import com.example.bankcards.dto.TransactionDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.TransactionException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransactionRepository;
import com.example.bankcards.service.TransactionService;
import com.example.bankcards.util.TransactionReferenceGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;
    private final TransactionReferenceGenerator referenceGenerator;

    @Override
    public List<TransactionDto> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(TransactionDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public TransactionDto getTransactionById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionException("Transaction not found with id: " + id));
        return TransactionDto.fromEntity(transaction);
    }
    @Override
    @Transactional
    public TransactionDto createTransaction(TransactionDto transactionDto) {
        Transaction transaction = transactionDto.toEntity();

        if (transactionDto.getCardId() != null) {
            Card card = cardRepository.findById(transactionDto.getCardId())
                    .orElseThrow(() -> new CardNotFoundException("Card not found with id: " + transactionDto.getCardId()));
            transaction.setCard(card);
        }

        transaction.setReference(referenceGenerator.generateReference());

        // Установите пользователя (нужно получить из контекста безопасности)
        // transaction.setUser(currentUser);

        Transaction savedTransaction = transactionRepository.save(transaction);
        return TransactionDto.fromEntity(savedTransaction);
    }


    @Override
    @Transactional
    public void deleteTransaction(Long id) {
        if (!transactionRepository.existsById(id)) {
            throw new TransactionException("Transaction not found with id: " + id);
        }
        transactionRepository.deleteById(id);
    }

    @Override
    public List<TransactionDto> getTransactionsByCardId(Long cardId) {
        if (!cardRepository.existsById(cardId)) {
            throw new CardNotFoundException("Card not found with id: " + cardId);
        }

        return transactionRepository.findByCardId(cardId).stream()
                .map(TransactionDto::fromEntity)
                .collect(Collectors.toList());
    }
    @Override
    public List<TransactionDto> getTransactionsByUserId(Long userId) {
        return transactionRepository.findByUserId(userId).stream()
                .map(TransactionDto::fromEntity)
                .collect(Collectors.toList());
    }
}