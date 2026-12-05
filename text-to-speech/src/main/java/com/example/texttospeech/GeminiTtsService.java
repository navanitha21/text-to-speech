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
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public byte[] generateSpeech(
            String text,
            String language,
            String voice
    ) throws Exception {

        String selectedVoice =
                (voice == null || voice.isBlank())
                ? "Kore"
                : voice.trim();

        String languageCode =
                (language != null &&
                 language.toLowerCase().contains("tamil"))
                ? "ta-IN"
                : "en-IN";

        var body = mapper.createObjectNode();

        var contents = body.putArray("contents");
        var userContent = contents.addObject();

        userContent.put("role", "user");

        var parts = userContent.putArray("parts");
        parts.addObject().put("text", text);

        var generationConfig =
                body.putObject("generationConfig");

        generationConfig.putArray("responseModalities")
                .add("AUDIO");

        var speechConfig =
                generationConfig.putObject("speechConfig");

        speechConfig.put("languageCode", languageCode);

        var voiceConfig =
                speechConfig.putObject("voiceConfig");

        var prebuiltVoiceConfig =
                voiceConfig.putObject("prebuiltVoiceConfig");

        prebuiltVoiceConfig.put("voiceName", selectedVoice);

        String url =
            "https://generativelanguage.googleapis.com/v1beta/models/"
            + "gemini-2.5-flash-preview-tts:generateContent";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("x-goog-api-key", apiKey.trim())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        mapper.writeValueAsString(body)))
                .build();

        HttpResponse<String> response =
                httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                    "Gemini error: " + response.body());
        }

        JsonNode result = mapper.readTree(response.body());

        JsonNode audioData = result
                .path("candidates")
                .path(0)
                .path("content")
                .path("parts")
                .path(0)
                .path("inlineData")
                .path("data");

        if (audioData.isMissingNode() ||
            audioData.asText().isEmpty()) {
            throw new RuntimeException(
                    "Audio data not found in Gemini response");
        }

        byte[] pcm = Base64.getDecoder()
                .decode(audioData.asText());

        return convertToWav(pcm);
    }

    private byte[] convertToWav(byte[] pcm) throws Exception {

        int sampleRate = 24000;
        int channels = 1;
        int bitsPerSample = 16;

        int byteRate = sampleRate * channels * bitsPerSample / 8;
        int totalDataLength = pcm.length + 36;

        java.io.ByteArrayOutputStream output =
                new java.io.ByteArrayOutputStream();

        java.io.DataOutputStream out =
                new java.io.DataOutputStream(output);

        out.writeBytes("RIFF");
        writeLittleEndian(out, totalDataLength, 4);
        out.writeBytes("WAVE");
        out.writeBytes("fmt ");
        writeLittleEndian(out, 16, 4);
        writeLittleEndian(out, 1, 2);
        writeLittleEndian(out, channels, 2);
        writeLittleEndian(out, sampleRate, 4);
        writeLittleEndian(out, byteRate, 4);
        writeLittleEndian(out, channels * bitsPerSample / 8, 2);
        writeLittleEndian(out, bitsPerSample, 2);
        out.writeBytes("data");
        writeLittleEndian(out, pcm.length, 4);
        out.write(pcm);
        out.flush();

        return output.toByteArray();
    }

    private void writeLittleEndian(
            java.io.DataOutputStream out,
            int value,
            int bytes
    ) throws Exception {

        for (int i = 0; i < bytes; i++) {
            out.writeByte(value & 0xff);
            value >>= 8;
        }
    }
}
