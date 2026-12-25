package br.com.edson.purchaseflowapi.exception;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ApiErrorResponseTest {

    @Test
    void shouldInitalizeErrorsAsEmpty(){
        ApiErrorResponse response = new ApiErrorResponse(
                LocalDateTime.now(),
               400,
               "Bad request",
               "Validation failed",
                "/api/purchases"
        );

        assertNotNull(response.getErrors());
        assertTrue(response.getErrors().isEmpty());
    }

    @Test
    void shouldSetErrors(){
        ApiErrorResponse response = new ApiErrorResponse(
                LocalDateTime.now(),
                400,
                "Bad request",
                "Validation failed",
                "/api/purchases"
        );;

        Map<String, String> errors = new HashMap<>();
        errors.put("description", "must not be blank");
        errors.put("amount", "must be greater than 0");

        response.setErrors(errors);

        assertEquals(errors, response.getErrors());
    }

    @Test
    void shouldKeepErrorsEmptyWhenNull(){
        ApiErrorResponse response = new ApiErrorResponse(
                LocalDateTime.now(),
                400,
                "Bad request",
                "Validation failed",
                "/api/purchases"
        );

        response.setErrors(null);

        assertNotNull(response.getErrors());
        assertTrue(response.getErrors().isEmpty());
    }
}