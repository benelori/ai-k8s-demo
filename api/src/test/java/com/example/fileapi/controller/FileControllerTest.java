package com.example.fileapi.controller;

import com.example.fileapi.service.JsonFileService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FileControllerTest {
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Test
    void returnsJsonFileContent() throws Exception {
        var service = new JsonFileService(objectMapper, "/unused") {
            @Override
            public com.fasterxml.jackson.databind.JsonNode readJson() throws JsonFileService.JsonFileException {
                try {
                    return objectMapper.readTree("{\"ok\":true}");
                } catch (Exception exception) {
                    throw new JsonFileService.JsonFileException("test failure", exception);
                }
            }
        };
        mockMvc = MockMvcBuilders.standaloneSetup(new FileController(service))
                .setControllerAdvice(new ApiExceptionHandler()).build();

        mockMvc.perform(get("/api/read-file"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(content().json("{\"ok\":true}"));
    }

    @Test
    void returnsSafeServerErrorWhenFileCannotBeRead() throws Exception {
        var service = new JsonFileService(objectMapper, "/unused") {
            @Override
            public com.fasterxml.jackson.databind.JsonNode readJson() throws JsonFileService.JsonFileException {
                throw new JsonFileService.JsonFileException("Configured JSON file is missing or unreadable");
            }
        };
        mockMvc = MockMvcBuilders.standaloneSetup(new FileController(service))
                .setControllerAdvice(new ApiExceptionHandler()).build();

        mockMvc.perform(get("/api/read-file"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(content().json("{\"error\":\"Configured JSON file is missing or unreadable\"}"));
    }
}
