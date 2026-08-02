package com.example.filefrontend.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.URI;

@Service
public class BackendClientService {
    private final RestClient restClient;
    private final String readFileUrl;

    public BackendClientService(
            RestClient.Builder restClientBuilder,
            @Value("${backend.base-url}") String backendBaseUrl) {
        this.restClient = restClientBuilder.build();
        this.readFileUrl = backendBaseUrl + "/api/read-file";
    }

    public JsonNode readFile() {
        try {
            JsonNode response = restClient.get()
                    .uri(URI.create(readFileUrl))
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null) {
                throw new BackendClientException("The backend returned an empty response.");
            }
            return response;
        } catch (BackendClientException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new BackendClientException("The backend could not be reached or returned invalid JSON.", exception);
        }
    }

    public static class BackendClientException extends RuntimeException {
        public BackendClientException(String message) {
            super(message);
        }

        public BackendClientException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
