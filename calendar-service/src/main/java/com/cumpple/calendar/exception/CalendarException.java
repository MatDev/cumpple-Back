package com.cumpple.calendar.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class CalendarException extends RuntimeException {
    public CalendarException(String message) {
        super(message);
    }
}
