package in.Aarti.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class OpenAIService { // 👈 RENAME: Must match file name and injection in Controller

    // 1. Inject values from application.properties
    private final String apiKey;
    private final String model;
    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OpenAIService(@Value("${openai.api.key}") String apiKey, @Value("${openai.model}") String model,
                         WebClient.Builder webClientBuilder) {
        this.apiKey = apiKey;
        this.model = model;
        // Initialize WebClient with the OpenAI base URL
        this.webClient = webClientBuilder.baseUrl("https://api.openai.com/v1").build();
    }

    public String generateAarti(String deityName) {
        String prompt = "एक सुंदर, सही और धार्मिक आरती लिखो: " + deityName + " की आरती। "
                + "सभी पंक्तियाँ नई लाइन में और पूरी हों।";

        OpenAIRequest requestBody = createRequestPayload(prompt, this.model);

        String response;
        try {
            response = webClient.post()
                    .uri("/chat/completions") 
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey) 
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .onStatus(status -> status.isError(), clientResponse -> clientResponse.bodyToMono(String.class)
                            .flatMap(msg -> Mono.error(
                                    new RuntimeException("API Error (" + clientResponse.statusCode() + "): " + msg))))
                    .bodyToMono(String.class)
                    .onErrorResume(e -> Mono.just("API_CALL_ERROR_PREFIX: " + e.getMessage())).block();
        } catch (Exception e) {
            return "API_CALL_ERROR_PREFIX: " + e.getMessage();
        }

        if (response.startsWith("API_CALL_ERROR_PREFIX:")) {
            return "आरती प्राप्त करने में समस्या! कृपया API Key और मॉडल कॉन्फ़िगरेशन (" + model + ") की जाँच करें: "
                    + response.substring(22);
        }
        return extractFullText(response);
    }

    private OpenAIRequest createRequestPayload(String prompt, String model) {
        OpenAIRequest.Message userMessage = new OpenAIRequest.Message("user", prompt);
        return new OpenAIRequest(model, List.of(userMessage));
    }

    private String extractFullText(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode content = root.at("/choices/0/message/content");

            if (root.has("error")) {
                return "OpenAI API Error: " + root.get("error").get("message").asText();
            }

            if (!content.isMissingNode() && content.isTextual()) {
                return content.asText().trim();
            }

            return "OpenAI API Error: The model did not generate readable text content.";

        } catch (Exception e) {
            return "आरती प्राप्त करने में समस्या! (JSON Parsing Failed):\n" + e.getMessage();
        }
    }
    
    // ----------------------------------------------------------------------------------
    // INTERNAL POJOS FOR SAFELY CONSTRUCTING THE JSON REQUEST BODY
    // ----------------------------------------------------------------------------------
    
    @Data
    private static class OpenAIRequest {
        private final String model;
        private final List<Message> messages;
        private final double temperature = 0.7;
        private final int maxTokens = 2048; 

        public OpenAIRequest(String model, List<Message> messages) {
            this.model = model;
            this.messages = messages;
        }

        @Data
        private static class Message {
            private final String role;
            private final String content;
        }
    }
}