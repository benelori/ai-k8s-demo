package com.example.filefrontend.controller;

import com.example.filefrontend.service.BackendClientService;
import com.example.filefrontend.service.BackendClientService.BackendClientException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
    private final BackendClientService backendClientService;
    private final ObjectMapper objectMapper;

    public PageController(BackendClientService backendClientService, ObjectMapper objectMapper) {
        this.backendClientService = backendClientService;
        this.objectMapper = objectMapper;
    }

    @GetMapping({"/", "/index.html"})
    public String index(Model model) {
        try {
            JsonNode response = backendClientService.readFile();
            model.addAttribute("message", response.path("message").asText("The backend returned JSON data."));
            model.addAttribute("json", formatJson(response));
            model.addAttribute("backendAvailable", true);
        } catch (BackendClientException exception) {
            model.addAttribute("error", exception.getMessage());
            model.addAttribute("backendAvailable", false);
        }
        return "index";
    }

    private String formatJson(JsonNode response) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(response);
        } catch (JsonProcessingException exception) {
            return response.toString();
        }
    }
}
