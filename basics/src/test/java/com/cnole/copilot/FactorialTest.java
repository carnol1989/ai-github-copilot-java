package com.cnole.copilot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class FactorialTest {

    @Test
    void factorialShouldThrowForNegativeInput() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Factorial.calculateFactorial(-5));

        assertEquals("Number must be non-negative.", exception.getMessage());
    }
}
