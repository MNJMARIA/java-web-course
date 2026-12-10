package com.cosmocats.cosmo_cats.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerFeatureTest {

    @Test
    void shouldReturn404ProblemDetailsWhenFeatureIsNotAvailable() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/cosmo-cats");

        ProblemDetail problem = new GlobalExceptionHandler()
                .handleFeatureNotAvailable(new FeatureNotAvailableException("cosmoCats"), request);

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(problem.getTitle()).isEqualTo("Feature not available");
        assertThat(problem.getDetail()).contains("cosmoCats");
        assertThat(problem.getInstance()).hasToString("/api/v1/cosmo-cats");
    }
}
