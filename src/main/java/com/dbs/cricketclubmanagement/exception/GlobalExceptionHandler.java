
package com.dbs.cricketclubmanagement.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;

import java.util.NoSuchElementException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(
            NoSuchElementException exception,
            HttpServletRequest request,
            Model model) {

        logger.warn("Requested resource not found: {}",
                request.getRequestURI());

        model.addAttribute("errorTitle", "Resource Not Found");
        model.addAttribute("errorMessage",
                "The requested record could not be found.");

        return "error";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleDataIntegrity(
            DataIntegrityViolationException exception,
            HttpServletRequest request,
            Model model) {

        logger.warn("Database constraint violation at {}",
                request.getRequestURI());

        model.addAttribute("errorTitle", "Data Conflict");
        model.addAttribute("errorMessage",
                "This operation could not be completed because the data conflicts with an existing record.");

        return "error";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGeneralException(
            Exception exception,
            HttpServletRequest request,
            Model model) {

        logger.error("Unexpected error while processing {}",
                request.getRequestURI(), exception);

        model.addAttribute("errorTitle", "Something Went Wrong");
        model.addAttribute("errorMessage",
                "An unexpected error occurred. Please try again later.");

        return "error";
    }
}
