package com.bubbletea.service;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.databind.JsonNode;

@Component
public class SuggestionAiClient {

    static final String COMPLETIONS_URL = "https://api.deepseek.com/chat/completions";
    private static final Duration TIMEOUT = Duration.ofSeconds(4);

    private final RestClient client;
    private final String apiKey;
    private final String model;

    @Autowired
    public SuggestionAiClient(
            @Value("${BUBBLETEA_AI_API_KEY:}") String apiKey,
            @Value("${BUBBLETEA_AI_MODEL:deepseek-flash}") String model) {
        this(providerClient(), apiKey, model);
    }

    SuggestionAiClient(RestClient client, String apiKey, String model) {
        this.client = client;
        this.apiKey = apiKey;
        this.model = model;
    }

    private static RestClient providerClient() {
        var httpClient = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
        var requests = new JdkClientHttpRequestFactory(httpClient);
        requests.setReadTimeout(TIMEOUT);
        return RestClient.builder().requestFactory(requests).build();
    }

    OptionalInt choose(List<Candidate> candidates) {
        if (apiKey.isBlank()) {
            return OptionalInt.empty();
        }

        try {
            JsonNode response = client.post()
                    .uri(COMPLETIONS_URL)
                    .headers(headers -> headers.setBearerAuth(apiKey))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody(candidates))
                    .retrieve()
                    .body(JsonNode.class);
            if (response == null) {
                return OptionalInt.empty();
            }
            String answer = response.path("choices").path(0).path("message").path("content").asText("").strip();
            int index = Integer.parseInt(answer) - 1;
            return index >= 0 && index < candidates.size() ? OptionalInt.of(index) : OptionalInt.empty();
        } catch (RestClientException | NumberFormatException exception) {
            return OptionalInt.empty();
        }
    }

    private Map<String, Object> requestBody(List<Candidate> candidates) {
        List<String> choices = new ArrayList<>();
        for (int index = 0; index < candidates.size(); index++) {
            Candidate candidate = candidates.get(index);
            choices.add("%d. %s with toppings %s (%d past purchases)".formatted(
                    index + 1, candidate.drinkName(), candidate.toppings(), candidate.purchases()));
        }

        return Map.of(
                "model", model,
                "max_tokens", 32,
                "thinking", Map.of("type", "disabled"),
                "messages", List.of(
                        Map.of("role", "system", "content",
                                "Choose one cup to suggest based on past purchases. The options are valid cups. "
                                        + "Favor frequent choices and use the given order to break ties. Reply only with its option number."),
                        Map.of("role", "user", "content", String.join("\n", choices))));
    }

    record Candidate(String drinkId, String drinkName, List<String> toppings, int purchases) {}
}
