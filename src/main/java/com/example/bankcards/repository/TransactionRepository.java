package com.example.bankcards.repository;

import com.example.bankcards.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserId(Long userId);
    List<Transaction> findByFromCardId(Long cardId);
    List<Transaction> findByToCardId(Long cardId);
    List<Transaction> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Transaction> findByCardId(Long cardId);
    List<Transaction> findByFromCardIdOrToCardId(Long fromCardId, Long toCardId);

}