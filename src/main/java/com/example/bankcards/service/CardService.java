package com.example.bankcards.service;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.CardOperationException;
import com.example.bankcards.exception.InsufficientFundsException;

import java.math.BigDecimal;
import java.util.List;

public interface CardService {
    List<CardDto> getAllCards();
    CardDto getCardById(Long id) throws CardNotFoundException;
    CardDto createCard(CardDto cardDto) throws CardOperationException;
    CardDto updateCard(Long id, CardDto cardDto) throws CardNotFoundException;
    void deleteCard(Long id) throws CardNotFoundException;
    CardDto deposit(Long cardId, BigDecimal amount) throws CardNotFoundException;
    CardDto withdraw(Long cardId, BigDecimal amount) throws CardNotFoundException, InsufficientFundsException;
    List<CardDto> getCardsByUserId(Long userId);
}