package com.example.bankcards.service;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.CardOperationException;
import com.example.bankcards.exception.InsufficientFundsException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.impl.CardServiceImpl;
import com.example.bankcards.util.CardNumberGenerator;
import com.example.bankcards.util.CvvGenerator;
import com.example.bankcards.util.ExpiryDateGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CardServiceImpl cardService;

    private Card testCard;
    private CardDto testCardDto;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@example.com");

        testCard = new Card();
        testCard.setId(1L);
        testCard.setCardNumber("4111111111111111");
        testCard.setCardHolderName("Test User");
        testCard.setExpirationDate(LocalDate.now().plusYears(3));
        testCard.setCvv("123");
        testCard.setBalance(BigDecimal.valueOf(1000));
        testCard.setCurrency("RUB");
        testCard.setUser(testUser);

        testCardDto = new CardDto();
        testCardDto.setId(1L);
        testCardDto.setCardNumber("4111111111111111");
        testCardDto.setBalance(BigDecimal.valueOf(1000));
        testCardDto.setCurrency("RUB");
        testCardDto.setIsActive(true);
        testCardDto.setUserId(1L);
    }

    @Test
    void testGetAllCards() {
        when(cardRepository.findAll()).thenReturn(List.of(testCard));

        List<CardDto> result = cardService.getAllCards();

        assertEquals(1, result.size());
        assertEquals(testCard.getId(), result.get(0).getId());
        verify(cardRepository, times(1)).findAll();
    }

    @Test
    void testGetCardById_Success() {
        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));

        CardDto result = cardService.getCardById(1L);

        assertNotNull(result);
        assertEquals(testCard.getId(), result.getId());
        verify(cardRepository, times(1)).findById(1L);
    }

    @Test
    void testGetCardById_NotFound() {
        when(cardRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class, () -> cardService.getCardById(1L));
        verify(cardRepository, times(1)).findById(1L);
    }

    @Test
    void testCreateCard_Success() {
        try (MockedStatic<CardNumberGenerator> cardNumberMock = mockStatic(CardNumberGenerator.class);
             MockedStatic<CvvGenerator> cvvMock = mockStatic(CvvGenerator.class);
             MockedStatic<ExpiryDateGenerator> expiryDateMock = mockStatic(ExpiryDateGenerator.class)) {

            cardNumberMock.when(CardNumberGenerator::generateVisaCard).thenReturn("4111111111111111");
            cvvMock.when(CvvGenerator::generateCvv).thenReturn("123");
            expiryDateMock.when(ExpiryDateGenerator::generateExpiryDate).thenReturn(LocalDate.now().plusYears(3));

            when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
            when(cardRepository.save(any(Card.class))).thenReturn(testCard);

            CardDto result = cardService.createCard(testCardDto);

            assertNotNull(result);
            assertEquals(testCard.getId(), result.getId());
            verify(userRepository, times(1)).findById(1L);
            verify(cardRepository, times(1)).save(any(Card.class));
        }
    }

    @Test
    void testCreateCard_UserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> cardService.createCard(testCardDto));
        verify(userRepository, times(1)).findById(1L);
        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void testUpdateCard_Success() {
        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);

        CardDto updatedDto = new CardDto();
        updatedDto.setBalance(BigDecimal.valueOf(2000));
        updatedDto.setCurrency("USD");
        updatedDto.setIsActive(false);

        CardDto result = cardService.updateCard(1L, updatedDto);

        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(2000), result.getBalance());
        assertEquals("USD", result.getCurrency());
        verify(cardRepository, times(1)).findById(1L);
        verify(cardRepository, times(1)).save(any(Card.class));
    }

    @Test
    void testDeposit_Success() {
        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);

        CardDto result = cardService.deposit(1L, BigDecimal.valueOf(500));

        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(1500), result.getBalance());
        verify(cardRepository, times(1)).findById(1L);
        verify(cardRepository, times(1)).save(any(Card.class));
    }

    @Test
    void testDeposit_InvalidAmount() {
        assertThrows(CardOperationException.class,
                () -> cardService.deposit(1L, BigDecimal.valueOf(-100)));
        verify(cardRepository, never()).findById(anyLong());
        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void testWithdraw_Success() {
        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);

        CardDto result = cardService.withdraw(1L, BigDecimal.valueOf(500));

        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(500), result.getBalance());
        verify(cardRepository, times(1)).findById(1L);
        verify(cardRepository, times(1)).save(any(Card.class));
    }

    @Test
    void testWithdraw_InsufficientFunds() {
        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));

        assertThrows(InsufficientFundsException.class,
                () -> cardService.withdraw(1L, BigDecimal.valueOf(2000)));
        verify(cardRepository, times(1)).findById(1L);
        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void testDeleteCard_Success() {
        when(cardRepository.existsById(1L)).thenReturn(true);

        cardService.deleteCard(1L);

        verify(cardRepository, times(1)).existsById(1L);
        verify(cardRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteCard_NotFound() {
        when(cardRepository.existsById(1L)).thenReturn(false);

        assertThrows(CardNotFoundException.class, () -> cardService.deleteCard(1L));
        verify(cardRepository, times(1)).existsById(1L);
        verify(cardRepository, never()).deleteById(anyLong());
    }

    @Test
    void testGetCardsByUserId_Success() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(cardRepository.findByUserId(1L)).thenReturn(List.of(testCard));

        List<CardDto> result = cardService.getCardsByUserId(1L);

        assertEquals(1, result.size());
        assertEquals(testCard.getId(), result.get(0).getId());
        verify(userRepository, times(1)).existsById(1L);
        verify(cardRepository, times(1)).findByUserId(1L);
    }

    @Test
    void testGetCardsByUserId_UserNotFound() {
        when(userRepository.existsById(1L)).thenReturn(false);

        assertThrows(UserNotFoundException.class, () -> cardService.getCardsByUserId(1L));
        verify(userRepository, times(1)).existsById(1L);
        verify(cardRepository, never()).findByUserId(anyLong());
    }
}