package com.example.fileapi.controller;

import com.example.fileapi.service.JsonFileService;
import com.example.fileapi.service.JsonFileService.JsonFileException;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class FileController {
    private final JsonFileService jsonFileService;

    public FileController(JsonFileService jsonFileService) {
        this.jsonFileService = jsonFileService;
    }

    @GetMapping(value = "/read-file", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonNode readFile() throws JsonFileException {
        return jsonFileService.readJson();
    }
}
