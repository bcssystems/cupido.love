package com.corazonmio.cupido.domain.profile.exception;

import java.time.LocalDate;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class InvalidBirthDateException extends AppException {
    public InvalidBirthDateException(LocalDate birthDate) {
        super(HttpStatus.BAD_REQUEST, "Invalid birth date: " + birthDate);
    }
}
