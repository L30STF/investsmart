package com.investsmart.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

class RegisterRequestTest {

    private static final Validator VALIDATOR =
            Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validRequestHasNoViolations() {
        var request = new RegisterRequest("Ana", "ana@example.com", "senha1234");

        assertThat(VALIDATOR.validate(request)).isEmpty();
    }

    @Test
    void blankNameIsRejected() {
        var request = new RegisterRequest("   ", "ana@example.com", "senha1234");

        assertThat(violatedFields(request)).containsExactly("name");
    }

    @Test
    void malformedEmailIsRejected() {
        var request = new RegisterRequest("Ana", "isso-nao-e-email", "senha1234");

        assertThat(violatedFields(request)).containsExactly("email");
    }

    @Test
    void shortPasswordIsRejected() {
        var request = new RegisterRequest("Ana", "ana@example.com", "1234567");

        assertThat(violatedFields(request)).containsExactly("password");
    }

    @Test
    void tooLongPasswordIsRejected() {
        var request = new RegisterRequest("Ana", "ana@example.com", "a".repeat(73));

        assertThat(violatedFields(request)).containsExactly("password");
    }

    @Test
    void toStringHidesPassword() {
        var request = new RegisterRequest("Ana", "ana@example.com", "senha1234");

        assertThat(request.toString()).doesNotContain("senha1234");
    }

    private Set<String> violatedFields(RegisterRequest request) {
        return VALIDATOR.validate(request).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(java.util.stream.Collectors.toSet());
    }
}