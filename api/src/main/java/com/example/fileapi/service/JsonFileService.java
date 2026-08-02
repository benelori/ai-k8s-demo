package com.example.fileapi.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class JsonFileService {
    private final ObjectMapper objectMapper;
    private final Path configuredPath;

    public JsonFileService(ObjectMapper objectMapper,
                           @Value("${json.file.path:/data/data.json}") String configuredPath) {
        if (configuredPath == null || configuredPath.isBlank()) {
            throw new IllegalArgumentException("JSON file path must not be blank");
        }
        this.configuredPath = Path.of(configuredPath).normalize();
        if (!this.configuredPath.isAbsolute()) {
            throw new IllegalArgumentException("JSON file path must be absolute");
        }
        this.objectMapper = objectMapper;
    }

    public JsonNode readJson() throws JsonFileException {
        if (!Files.isRegularFile(configuredPath) || !Files.isReadable(configuredPath)) {
            throw new JsonFileException("Configured JSON file is missing or unreadable");
        }
        try {
            return objectMapper.readTree(configuredPath.toFile());
        } catch (JsonProcessingException exception) {
            throw new JsonFileException("Configured file contains invalid JSON", exception);
        } catch (IOException exception) {
            throw new JsonFileException("Configured JSON file could not be read", exception);
        }
    }

    public static class JsonFileException extends Exception {
        public JsonFileException(String message) {
            super(message);
        }

        public JsonFileException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
