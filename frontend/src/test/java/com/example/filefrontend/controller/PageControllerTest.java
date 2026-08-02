package com.example.filefrontend.controller;

import com.example.filefrontend.service.BackendClientService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestClient;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

class PageControllerTest {
    private final FakeBackendClientService backendClientService = new FakeBackendClientService();
    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new PageController(backendClientService, new ObjectMapper()))
            .build();

    private static class FakeBackendClientService extends BackendClientService {
        private com.fasterxml.jackson.databind.JsonNode response;
        private RuntimeException failure;

        private FakeBackendClientService() {
            super(RestClient.builder(), "http://unused.test");
        }

        @Override
        public com.fasterxml.jackson.databind.JsonNode readFile() {
            if (failure != null) {
                throw failure;
            }
            return response;
        }
    }

    @Test
    void rendersMessageReturnedByBackend() throws Exception {
        backendClientService.response = new ObjectMapper().readTree("{\"message\":\"Hello browser\"}");

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("message", "Hello browser"))
                .andExpect(model().attribute("backendAvailable", true));
    }

    @Test
    void rendersUsefulErrorWhenBackendFails() throws Exception {
        backendClientService.failure = new BackendClientService.BackendClientException("The backend could not be reached.");

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("error", "The backend could not be reached."))
                .andExpect(model().attribute("backendAvailable", false));
    }
}
