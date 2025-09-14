package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.InsufficientFundsException;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
@Tag(name = "Card Management", description = "API для управления банковскими картами")
public class CardController {

    private final CardService cardService;

    @GetMapping
    @Operation(summary = "Получить все карты", description = "Возвращает список всех карт")
    public ResponseEntity<List<CardDto>> getAllCards() {
        return ResponseEntity.ok(cardService.getAllCards());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить карту по ID", description = "Возвращает информацию о конкретной карте")
    public ResponseEntity<CardDto> getCardById(@PathVariable Long id) {
        return ResponseEntity.ok(cardService.getCardById(id));
    }

    @PostMapping
    @Operation(summary = "Создать новую карту", description = "Создает новую банковскую карту")
    public ResponseEntity<CardDto> createCard(@RequestBody CardDto cardDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cardService.createCard(cardDto));
    }

    @PostMapping("/{id}/deposit")
    @Operation(summary = "Пополнить карту", description = "Пополняет баланс карты")
    public ResponseEntity<CardDto> deposit(@PathVariable Long id, @RequestBody BigDecimal amount) {
        return ResponseEntity.ok(cardService.deposit(id, amount));
    }

    @PostMapping("/{id}/withdraw")
    @Operation(summary = "Снять с карты", description = "Снимает средства с карты")
    public ResponseEntity<CardDto> withdraw(@PathVariable Long id, @RequestBody BigDecimal amount) {
        return ResponseEntity.ok(cardService.withdraw(id, amount));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить карту", description = "Удаляет банковскую карту")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        cardService.deleteCard(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Получить карты пользователя", description = "Возвращает список всех карт пользователя")
    public ResponseEntity<List<CardDto>> getCardsByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(cardService.getCardsByUserId(userId));
    }
}