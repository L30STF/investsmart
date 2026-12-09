package com.investsmart.common.exception;

import static org.assertj.core.api.Assertions.assertThat;

import com.investsmart.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(
        controllers = GlobalExceptionHandlerTest.ThrowingController.class,
        properties = "logging.level.com.investsmart.common.exception.GlobalExceptionHandler=OFF")
@Import({GlobalExceptionHandler.class, GlobalExceptionHandlerTest.ThrowingController.class, SecurityConfig.class})
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvcTester mvc;

    @Test
    void resourceNotFoundReturns404() {
        assertThat(mvc.get().uri("/test-errors/not-found"))
                .hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson()
                .extractingPath("$.detail").isEqualTo("Portfolio not found");
    }

    @Test
    void conflictReturns409() {
        assertThat(mvc.get().uri("/test-errors/conflict"))
                .hasStatus(HttpStatus.CONFLICT)
                .bodyJson()
                .extractingPath("$.detail").isEqualTo("Email already registered");
    }

    @Test
    void businessRuleReturns422() {
        assertThat(mvc.get().uri("/test-errors/business-rule"))
                .hasStatus(422)
                .bodyJson()
                .extractingPath("$.detail").isEqualTo("Sale exceeds available quantity");
    }

    @Test
    void unexpectedErrorReturns500WithoutLeakingDetails() {
        assertThat(mvc.get().uri("/test-errors/unexpected"))
                .hasStatus(HttpStatus.INTERNAL_SERVER_ERROR)
                .bodyJson()
                .extractingPath("$.detail").isEqualTo("An unexpected error occurred.");
    }

    @Test
    void unknownRouteReturnsProblemDetail404() {
        assertThat(mvc.get().uri("/this/route/does/not/exist"))
                .hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson()
                .extractingPath("$.title").isEqualTo("Not Found");
    }

    @RestController
    @RequestMapping("/test-errors")
    static class ThrowingController {

        @GetMapping("/not-found")
        void notFound() {
            throw new ResourceNotFoundException("Portfolio not found");
        }

        @GetMapping("/conflict")
        void conflict() {
            throw new ConflictException("Email already registered");
        }

        @GetMapping("/business-rule")
        void businessRule() {
            throw new BusinessRuleException("Sale exceeds available quantity");
        }

        @GetMapping("/unexpected")
        void unexpected() {
            throw new IllegalStateException("secret internal detail");
        }
    }
}