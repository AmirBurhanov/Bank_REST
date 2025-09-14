package com.example.bankcards.service.impl;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.CardOperationException;
import com.example.bankcards.exception.InsufficientFundsException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.CardService;
import com.example.bankcards.util.CardNumberGenerator;
import com.example.bankcards.util.CvvGenerator;
import com.example.bankcards.util.ExpiryDateGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardNumberGenerator cardNumberGenerator;
    private final CvvGenerator cvvGenerator;
    private final ExpiryDateGenerator expiryDateGenerator;

    @Override
    public List<CardDto> getAllCards() {
        return cardRepository.findAll().stream()
                .map(CardDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public CardDto getCardById(Long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException("Card not found with id: " + id));
        return CardDto.fromEntity(card);
    }

    @Override
    @Transactional
    public CardDto createCard(CardDto cardDto) {
        Card card = cardDto.toEntity();

        // Generate card details
        card.setCardNumber(CardNumberGenerator.generateVisaCard());
        card.setCvv(CvvGenerator.generateCvv());
        card.setExpirationDate(ExpiryDateGenerator.generateExpiryDate());

        // Set user if userId is provided
        if (cardDto.getUserId() != null) {
            User user = userRepository.findById(cardDto.getUserId())
                    .orElseThrow(() -> new UserNotFoundException("User not found with id: " + cardDto.getUserId()));
            card.setUser(user);
        }

        Card savedCard = cardRepository.save(card);
        return CardDto.fromEntity(savedCard);
    }

    @Override
    @Transactional
    public CardDto updateCard(Long id, CardDto cardDto) {
        Card existingCard = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException("Card not found with id: " + id));

        // Update only allowed fields
        if (cardDto.getBalance() != null) {
            existingCard.setBalance(cardDto.getBalance());
        }
        if (cardDto.getCurrency() != null) {
            existingCard.setCurrency(cardDto.getCurrency());
        }
        if (cardDto.getIsActive() != null) {
            existingCard.setIsActive(cardDto.getIsActive());
        }

        Card updatedCard = cardRepository.save(existingCard);
        return CardDto.fromEntity(updatedCard);
    }

    @Override
    @Transactional
    public void deleteCard(Long id) {
        if (!cardRepository.existsById(id)) {
            throw new CardNotFoundException("Card not found with id: " + id);
        }
        cardRepository.deleteById(id);
    }

    @Override
    @Transactional
    public CardDto deposit(Long cardId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CardOperationException("Deposit amount must be positive");
        }

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException("Card not found with id: " + cardId));

        card.setBalance(card.getBalance().add(amount));
        Card updatedCard = cardRepository.save(card);

        return CardDto.fromEntity(updatedCard);
    }

    @Override
    @Transactional
    public CardDto withdraw(Long cardId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CardOperationException("Withdrawal amount must be positive");
        }

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException("Card not found with id: " + cardId));

        if (card.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds for withdrawal");
        }

        card.setBalance(card.getBalance().subtract(amount));
        Card updatedCard = cardRepository.save(card);

        return CardDto.fromEntity(updatedCard);
    }

    @Override
    public List<CardDto> getCardsByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException("User not found with id: " + userId);
        }

        return cardRepository.findByUserId(userId).stream()
                .map(CardDto::fromEntity)
                .collect(Collectors.toList());
    }
}