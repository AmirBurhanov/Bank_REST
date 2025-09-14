package com.example.bankcards.dto;

import com.example.bankcards.entity.Card;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CardDto {
    private Long id;
    private String cardNumber;
    private BigDecimal balance;
    private String currency;
    private Boolean isActive;
    private Long userId;
    private String cvv;
    private String expiryDate;
    private String cardHolderName;
    private String cardType;

    // Метод для преобразования Entity в DTO
    public static CardDto fromEntity(Card card) {
        CardDto dto = new CardDto();
        dto.setId(card.getId());
        dto.setCardNumber(card.getCardNumber());
        dto.setBalance(card.getBalance());
        dto.setCurrency(card.getCurrency());
        dto.setIsActive(card.getIsActive());
        dto.setCvv(card.getCvv());
        dto.setExpiryDate(card.getExpiryDate());
        dto.setCardHolderName(card.getCardHolderName());
        dto.setCardType(card.getCardType() != null ? card.getCardType().name() : null);
        if (card.getUser() != null) {
            dto.setUserId(card.getUser().getId());
        }
        return dto;
    }

    // Метод для преобразования DTO в Entity
    public Card toEntity() {
        Card card = new Card();
        card.setId(this.id);
        card.setCardNumber(this.cardNumber);
        card.setBalance(this.balance);
        card.setCurrency(this.currency);
        card.setIsActive(this.isActive);
        card.setCvv(this.cvv);
        card.setExpiryDate(this.expiryDate);
        card.setCardHolderName(this.cardHolderName);
        if (this.cardType != null) {
            card.setCardType(Card.CardType.valueOf(this.cardType));
        }
        // User устанавливается отдельно через сервис
        return card;
    }
}