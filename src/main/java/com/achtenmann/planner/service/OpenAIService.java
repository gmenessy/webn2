package com.achtenmann.planner.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OpenAIService {

    @Value("${OPENAI_API_KEY:}")
    private String apiKey;

    private static final String API_URL = "https://api.openai.com/v1/chat/completions";
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public OpenAIService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public String generateResponse(String systemPrompt, String userPrompt) {
        if (apiKey == null || apiKey.isEmpty()) {
            return generateMockResponse(systemPrompt);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "gpt-4o-mini");

        List<Map<String, String>> messages = new ArrayList<>();
        Map<String, String> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", systemPrompt);
        messages.add(systemMessage);

        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", userPrompt);
        messages.add(userMessage);

        requestBody.put("messages", messages);
        requestBody.put("temperature", 0.7);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(API_URL, request, String.class);
            JsonNode rootNode = objectMapper.readTree(response.getBody());
            return rootNode.path("choices").get(0).path("message").path("content").asText();
        } catch (Exception e) {
            e.printStackTrace();
            return "Fehler bei der Kommunikation mit der API: " + e.getMessage();
        }
    }

    private String generateMockResponse(String systemPrompt) {
        if (systemPrompt.contains("Aggregator") || systemPrompt.contains("Konsens")) {
            return "Basierend auf den bisherigen Meinungen zeichnet sich ein Konsens ab: Das Vorgehen bietet große Chancen, aber auch strukturelle Herausforderungen, die wir im Detail betrachten müssen. Eine vorsichtige Umsetzung wird empfohlen.";
        } else if (systemPrompt.contains("Dissens") || systemPrompt.contains("Achter Mann") || systemPrompt.contains("Kritik")) {
            return "Ich widerspreche dem Konsens vehement. Wir übersehen fundamentale Risiken in der aktuellen Strategie. Die Annahme, dass der Markt bereit ist, halte ich für naiv, und wir benötigen dringend einen Notfallplan.";
        } else if (systemPrompt.contains("Synthesizer")) {
            return "{\"synthesis\":\"Das Projekt wurde umfassend analysiert. Während es starke Unterstützung für die Machbarkeit gibt, wurden durch den kritischen Prozess signifikante operative Risiken identifiziert.\", \"pros\":[\"Innovativ\", \"Erster am Markt\", \"Skalierbar\"], \"cons\":[\"Hohe Initialkosten\", \"Technologische Unsicherheit\"], \"risks\":[\"Marktakzeptanz\", \"Regulatorische Hürden\"], \"recommendations\":[\"Pilotprojekt starten\", \"Compliance prüfen\"]}";
        }
        return "Als Experte analysiere ich diesen Fall wie folgt: Ich sehe einige interessante Punkte in der Fragestellung und dem Kontext. Wir sollten hier systematisch vorgehen.";
    }
}
