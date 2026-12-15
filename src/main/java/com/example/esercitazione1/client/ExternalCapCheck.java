package com.example.esercitazione1.client;

import com.example.esercitazione1.controller.model.response.ExternalCapCheckResponse;
import com.example.esercitazione1.exception.ApiErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ExternalCapCheck {

    private final RestClient restClient;

    public ExternalCapCheck(
            RestClient.Builder restClientBuilder,
            @Value("${external.cap-check.base-url:http://localhost:1080}") String baseUrl) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
    }

    public ExternalCapCheckResponse checkCap(String cap) {
        try {
            return restClient.get()
                    .uri("/cap-check/{cap}", cap)
                    .retrieve()
                    .body(ExternalCapCheckResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ApiErrorResponse(HttpStatus.NOT_FOUND.value(), e.toString(), "CAP not found: " + cap);
        }
        catch (RestClientException e) {
            throw new ApiErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.toString(), "Error while checking CAP: " + cap);
        }
    }
}
