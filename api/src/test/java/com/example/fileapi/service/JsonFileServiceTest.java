package com.example.fileapi.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JsonFileServiceTest {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void readsConfiguredJsonFile() throws Exception {
        Path file = Files.createTempFile("file-api", ".json");
        Files.writeString(file, "{\"name\":\"demo\"}");

        var result = new JsonFileService(objectMapper, file.toString()).readJson();

        assertEquals("demo", result.get("name").asText());
        Files.deleteIfExists(file);
    }

    @Test
    void rejectsMissingFile() {
        var service = new JsonFileService(objectMapper, "/does/not/exist.json");

        assertThrows(JsonFileService.JsonFileException.class, service::readJson);
    }

    @Test
    void rejectsInvalidJson() throws Exception {
        Path file = Files.createTempFile("file-api", ".json");
        Files.writeString(file, "not json");

        assertThrows(JsonFileService.JsonFileException.class,
                () -> new JsonFileService(objectMapper, file.toString()).readJson());
        Files.deleteIfExists(file);
    }
}
