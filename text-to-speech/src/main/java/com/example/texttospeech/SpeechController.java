package com.example.texttospeech;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class SpeechController {

    private final GeminiTtsService geminiTtsService;

    public SpeechController(GeminiTtsService geminiTtsService) {
        this.geminiTtsService = geminiTtsService;
    }

    @GetMapping("/speech")
    public String convertText(@RequestParam String text) {
        if (text == null || text.trim().isEmpty()) {
            return "Please enter some text!";
        }
        return "Your text is: " + text;
    }

    @GetMapping("/health")
    public String healthCheck() {
        return "Backend is working!";
    }

    @GetMapping("/voices")
    public String getVoices() {
        return "Voice API is working!";
    }

    @PostMapping(
        value = "/tts",
        produces = "audio/wav"
    )
    public ResponseEntity<?> generateSpeech(
            @RequestBody TtsRequest request) {

        if (request.getText() == null ||
                request.getText().trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Please enter some text!");
        }

        try {
            byte[] audio = geminiTtsService.generateSpeech(
                request.getText(),
                request.getLanguage(),
                request.getVoice()
            );

            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=speech.wav")
                .contentType(MediaType.parseMediaType("audio/wav"))
                .body(audio);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                .body("Speech generation failed. Please try again.");
        }
    }
}