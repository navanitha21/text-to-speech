package com.example.texttospeech;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;

@Service
public class GeminiTtsService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final ObjectMapper mapper = new ObjectMapper();

    public byte[] generateSpeech(String text, String language, String voice) throws Exception {

        var body = mapper.createObjectNode();
        body.put("model", "gemini-3.8-flash-tts");

        var input = body.putArray("input");
        var userInput = input.addObject();
        userInput.put("type", "user_input");

        var content = userInput.putArray("content");
        var textPart = content.addObject();
        textPart.put("type", "text");
        textPart.put("text", text);

        body.putObject("response_format").put("type", "audio");
        String selectedVoice = (voice == null || voice.isBlank())
        ? "Kore"
        : voice.trim();

        var speechConfig = body.putObject("generation_config")
        .putArray("speech_config")
        .addObject();
        speechConfig.put("voice",  selectedVoice);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(
                "https://generativelanguage.googleapis.com/v1beta/interactions"
            ))
            .header("x-goog-api-key", apiKey)
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(
                mapper.writeValueAsString(body)
            ))
            .build();

        HttpResponse<String> response =
            HttpClient.newHttpClient().send(
                request, HttpResponse.BodyHandlers.ofString()
            );

        if (response.statusCode() != 200) {
            throw new RuntimeException("Gemini error: " + response.body());
        }

        JsonNode result = mapper.readTree(response.body());

        for (JsonNode step : result.path("steps")) {
            if ("model_output".equals(step.path("type").asText())) {
                for (JsonNode part : step.path("content")) {
                    if ("audio".equals(part.path("type").asText())) {
                        String data = part.path("data").asText();

                        if (!data.isEmpty()) {
                            return Base64.getDecoder().decode(data);
                        }
                    }
                }
            }
        }

        throw new RuntimeException("Audio data not found");
    }
}