package com.example.esercitazione1.client;

import com.example.esercitazione1.controller.model.response.ExternalCapCheckResponse;
import com.example.esercitazione1.exception.ApiErrorResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockserver.integration.ClientAndServer;
import org.mockserver.model.Delay;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;

class ExternalCapCheckTest {

    private ClientAndServer mockServer;

    @BeforeEach
    void startMockServer() {
        mockServer = ClientAndServer.startClientAndServer(1080);
    }

    @AfterEach
    void stopMockServer() {
        mockServer.stop();
    }

    @Test
    void checkCapReturnsValidTrueForValidCap() {
        mockServer.when(request().withMethod("GET").withPath("/api/indirizzi/verifica").withQueryStringParameter("cap", "20100"))
                .respond(response().withStatusCode(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"cap\":\"20100\",\"comune\":\"Milano\",\"valido\":true}"));

        ExternalCapCheckResponse result = client(RestClient.builder()).checkCap("20100");

        assertEquals("20100", result.getCap());
        assertTrue(result.getValido());
    }

    @Test
    void checkCapReturnsValidFalseForInvalidCap() {
        mockServer.when(request().withMethod("GET").withPath("/api/indirizzi/verifica").withQueryStringParameter("cap", "00000"))
                .respond(response().withStatusCode(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"cap\":\"00000\",\"comune\":null,\"valido\":false}"));

        ExternalCapCheckResponse result = client(RestClient.builder()).checkCap("00000");

        assertEquals("00000", result.getCap());
        assertFalse(result.getValido());
    }

    @Test
    void checkService500Response() {
        mockServer.when(request().withMethod("GET").withPath("/api/indirizzi/verifica").withQueryStringParameter("cap", "20100"))
                .respond(response().withStatusCode(500));

        ApiErrorResponse exception = assertThrows(ApiErrorResponse.class,
                () -> client(RestClient.builder()).checkCap("20100"));

        assertEquals(500, exception.getStatus());
    }

    @Test
    void checkServiceTimeout() {
        mockServer.when(request().withMethod("GET").withPath("/api/indirizzi/verifica").withQueryStringParameter("cap", "20100"))
                .respond(response().withStatusCode(200)
                        .withHeader("Content-Type", "application/json")
                        .withDelay(new Delay(TimeUnit.MILLISECONDS, 1000))
                        .withBody("{\"cap\":\"20100\",\"valido\":true}"));
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setReadTimeout(Duration.ofMillis(100));

        ApiErrorResponse exception = assertThrows(ApiErrorResponse.class,
                () -> client(RestClient.builder().requestFactory(requestFactory)).checkCap("20100"));

        assertEquals(500, exception.getStatus());
        assertTrue(exception.getError().toLowerCase().contains("timed out"));
    }

    private ExternalCapCheck client(RestClient.Builder builder) {
        return new ExternalCapCheck(builder.baseUrl("http://localhost:1080").build());
    }
}
