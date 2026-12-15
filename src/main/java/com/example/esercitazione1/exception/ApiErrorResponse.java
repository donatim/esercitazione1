package com.example.esercitazione1.exception;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApiErrorResponse extends RuntimeException {
    private int status;
    private String error;
    private String message;
}
