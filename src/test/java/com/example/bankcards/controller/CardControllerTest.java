package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.InsufficientFundsException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.service.CardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CardControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CardService cardService;

    @InjectMocks
    private CardController cardController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // Инициализация MockMvc перед каждым тестом
    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(cardController)
                .build();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetAllCards() throws Exception {
        CardDto cardDto = new CardDto();
        cardDto.setId(1L);
        cardDto.setCardNumber("4111111111111111");
        cardDto.setBalance(BigDecimal.valueOf(1000));

        when(cardService.getAllCards()).thenReturn(List.of(cardDto));

        mockMvc.perform(get("/api/cards")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].cardNumber").value("4111111111111111"));

        verify(cardService, times(1)).getAllCards();
    }

    @Test
    @WithMockUser
    void testGetCardById_Success() throws Exception {
        CardDto cardDto = new CardDto();
        cardDto.setId(1L);
        cardDto.setCardNumber("4111111111111111");

        when(cardService.getCardById(1L)).thenReturn(cardDto);

        mockMvc.perform(get("/api/cards/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.cardNumber").value("4111111111111111"));

        verify(cardService, times(1)).getCardById(1L);
    }

    @Test
    @WithMockUser
    void testGetCardById_NotFound() throws Exception {
        when(cardService.getCardById(1L)).thenThrow(new CardNotFoundException("Card not found"));

        mockMvc.perform(get("/api/cards/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(cardService, times(1)).getCardById(1L);
    }

    @Test
    @WithMockUser
    void testCreateCard_Success() throws Exception {
        CardDto cardDto = new CardDto();
        cardDto.setUserId(1L);
        cardDto.setCurrency("RUB");

        CardDto createdCard = new CardDto();
        createdCard.setId(1L);
        createdCard.setCardNumber("4111111111111111");

        when(cardService.createCard(any(CardDto.class))).thenReturn(createdCard);

        mockMvc.perform(post("/api/cards")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.cardNumber").value("4111111111111111"));

        verify(cardService, times(1)).createCard(any(CardDto.class));
    }

    @Test
    @WithMockUser
    void testDeposit_Success() throws Exception {
        CardDto cardDto = new CardDto();
        cardDto.setId(1L);
        cardDto.setBalance(BigDecimal.valueOf(1500));

        when(cardService.deposit(1L, BigDecimal.valueOf(500))).thenReturn(cardDto);

        mockMvc.perform(post("/api/cards/1/deposit")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1500));

        verify(cardService, times(1)).deposit(1L, BigDecimal.valueOf(500));
    }

    @Test
    @WithMockUser
    void testWithdraw_Success() throws Exception {
        CardDto cardDto = new CardDto();
        cardDto.setId(1L);
        cardDto.setBalance(BigDecimal.valueOf(500));

        when(cardService.withdraw(1L, BigDecimal.valueOf(500))).thenReturn(cardDto);

        mockMvc.perform(post("/api/cards/1/withdraw")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(500));

        verify(cardService, times(1)).withdraw(1L, BigDecimal.valueOf(500));
    }

    @Test
    @WithMockUser
    void testWithdraw_InsufficientFunds() throws Exception {
        when(cardService.withdraw(1L, BigDecimal.valueOf(2000)))
                .thenThrow(new InsufficientFundsException("Insufficient funds"));

        mockMvc.perform(post("/api/cards/1/withdraw")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("2000"))
                .andExpect(status().isBadRequest());

        verify(cardService, times(1)).withdraw(1L, BigDecimal.valueOf(2000));
    }

    @Test
    @WithMockUser
    void testDeleteCard_Success() throws Exception {
        doNothing().when(cardService).deleteCard(1L);

        mockMvc.perform(delete("/api/cards/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        verify(cardService, times(1)).deleteCard(1L);
    }

    @Test
    @WithMockUser
    void testGetCardsByUserId_Success() throws Exception {
        CardDto cardDto = new CardDto();
        cardDto.setId(1L);
        cardDto.setCardNumber("4111111111111111");

        when(cardService.getCardsByUserId(1L)).thenReturn(List.of(cardDto));

        mockMvc.perform(get("/api/cards/user/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].cardNumber").value("4111111111111111"));

        verify(cardService, times(1)).getCardsByUserId(1L);
    }

    @Test
    @WithMockUser
    void testGetCardsByUserId_NotFound() throws Exception {
        when(cardService.getCardsByUserId(1L))
                .thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(get("/api/cards/user/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(cardService, times(1)).getCardsByUserId(1L);
    }
}