package com.investsmart.system;

import static org.assertj.core.api.Assertions.assertThat;

import com.investsmart.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@WebMvcTest(SystemController.class)
@Import(SecurityConfig.class)
class SystemControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @Test
    void statusReturnsApplicationNameAndUp() {
        assertThat(mvc.get().uri("/api/v1/system/status"))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.status").isEqualTo("UP");
    }
}