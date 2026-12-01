package com.akhil.banking.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SecurityException.class)
    public String handleSecurityException(
            SecurityException ex, Model model) {

        model.addAttribute("error",
                "You are not authorized to perform this action.");

        return "error";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgumentException(
            IllegalArgumentException ex, Model model) {

        model.addAttribute("error", ex.getMessage());

        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneralException(
            Exception ex, Model model) {

        model.addAttribute("error",
                "Something went wrong. Please try again.");

        return "error";
    }
}