package it.lucai.chatbackend;

import java.util.List;

public record ChatCompletionRequest(String model, List<ChatRequest.Message> messages) {
}
