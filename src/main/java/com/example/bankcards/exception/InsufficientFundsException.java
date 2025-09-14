package com.example.bankcards.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(String message) {
        super(message);
    }

    public InsufficientFundsException(String cardNumber, Double available, Double required) {
        super(String.format("Insufficient funds on card %s. Available: %.2f, Required: %.2f",
                cardNumber, available, required));
    }
}