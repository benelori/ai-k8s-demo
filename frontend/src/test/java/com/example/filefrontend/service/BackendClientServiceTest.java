package com.example.filefrontend.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

class BackendClientServiceTest {
    @Test
    void reportsBackendFailureWithoutExposingImplementationDetails() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        BackendClientService service = new BackendClientService(builder, "http://backend.test");

        server.expect(requestTo("http://backend.test/api/read-file"))
                .andRespond(withStatus(HttpStatus.BAD_GATEWAY));

        BackendClientService.BackendClientException exception = assertThrows(
                BackendClientService.BackendClientException.class, service::readFile);

        assertEquals("The backend could not be reached or returned invalid JSON.", exception.getMessage());
    }
}
