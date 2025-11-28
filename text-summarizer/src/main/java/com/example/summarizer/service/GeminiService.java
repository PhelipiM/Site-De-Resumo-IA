package com.example.summarizer.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
public class GeminiService {

    private final WebClient webClient;
    private final String apiKey;

    public GeminiService(@Value("${gemini.api.key:}") String apiKey) {
        this.apiKey = apiKey;

        this.webClient = WebClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com")
                .build();
    }

    public String summarizeWithGemini(String inputText) {

        if (apiKey == null || apiKey.isBlank()) {
            return basicExtractiveSummary(inputText);
        }

        String prompt =
                "Resuma o texto abaixo em no máximo 3 linhas, mantendo apenas as ideias principais:\n\n"
                        + inputText;

        Map<String, Object> body = Map.of(
                "contents", new Object[]{
                        Map.of("role", "user",
                                "parts", new Object[]{
                                        Map.of("text", prompt)
                                })
                }
        );

        try {
            Map response = webClient.post()
                    .uri("/v1/models/gemini-2.5-flash:generateContent?key=" + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response == null) return basicExtractiveSummary(inputText);

            var candidates = (java.util.List<?>) response.get("candidates");
            if (candidates != null && !candidates.isEmpty()) {

                var first = (Map<?, ?>) candidates.get(0);
                var content = (Map<?, ?>) first.get("content");

                if (content != null) {
                    var parts = (java.util.List<?>) content.get("parts");

                    if (parts != null && !parts.isEmpty()) {
                        var part = (Map<?, ?>) parts.get(0);

                        Object textObj = part.get("text");
                        if (textObj != null) {
                            return textObj.toString();
                        }
                    }
                }
            }

            return basicExtractiveSummary(inputText);

        } catch (Exception e) {
            e.printStackTrace();
            return basicExtractiveSummary(inputText);
        }
    }

    private String basicExtractiveSummary(String text) {
        if (text == null || text.isBlank()) return "";
        String[] sentences = text.split("(?<=[\\.\\!\\?])\\s+");
        int max = Math.min(3, sentences.length);
        return String.join(" ", java.util.Arrays.copyOfRange(sentences, 0, max));
    }
}
