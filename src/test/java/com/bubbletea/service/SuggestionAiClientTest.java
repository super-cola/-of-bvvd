package com.bubbletea.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.bubbletea.service.SuggestionAiClient.Candidate;
import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class SuggestionAiClientTest {

    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final List<Candidate> candidates = List.of(
            new Candidate("D01", "Classic Milk Tea", List.of("PEARL"), 3),
            new Candidate("D03", "Mango Fruit Tea", List.of(), 2));

    @Test
    void sendsOnlyCandidateSummariesAndReadsAnOptionNumber() {
        server.expect(requestTo(SuggestionAiClient.COMPLETIONS_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer test-key"))
                .andExpect(jsonPath("$.model").value("deepseek-flash"))
                .andExpect(jsonPath("$.messages[1].content")
                        .value("1. Classic Milk Tea with toppings [PEARL] (3 past purchases)\n"
                                + "2. Mango Fruit Tea with toppings [] (2 past purchases)"))
                .andRespond(withSuccess("""
                        {"choices":[{"message":{"content":"2"}}]}
                        """, MediaType.APPLICATION_JSON));

        assertEquals(OptionalInt.of(1), client("test-key").choose(candidates));
        server.verify();
    }

    @Test
    void rejectsAnOptionOutsideTheMenuOfCandidates() {
        server.expect(requestTo(SuggestionAiClient.COMPLETIONS_URL))
                .andRespond(withSuccess("""
                        {"choices":[{"message":{"content":"3"}}]}
                        """, MediaType.APPLICATION_JSON));

        assertTrue(client("test-key").choose(candidates).isEmpty());
        server.verify();
    }

    @Test
    void fallsBackWhenTheProviderFails() {
        server.expect(requestTo(SuggestionAiClient.COMPLETIONS_URL)).andRespond(withServerError());

        assertTrue(client("test-key").choose(candidates).isEmpty());
        server.verify();
    }

    @Test
    void makesNoRequestWithoutAKey() {
        assertTrue(client("").choose(candidates).isEmpty());
        server.verify();
    }

    private SuggestionAiClient client(String key) {
        return new SuggestionAiClient(builder.build(), key, "deepseek-flash");
    }
}
