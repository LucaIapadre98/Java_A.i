package it.lucai.chatbackend;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ChatService {

	private static final Logger logger = LoggerFactory.getLogger(ChatService.class);

	private final RestClient restClient;
	private final String model;

	public ChatService(@Value("${ai.base-url}") String baseUrl, @Value("${ai.model}") String model) {
		this.restClient = RestClient.builder().baseUrl(baseUrl).build();
		this.model = model;
	}

	public ChatResponse reply(ChatRequest request) {
		try {
			var response = restClient.post()
					.uri("/chat/completions")
					.body(new ChatCompletionRequest(model, request.messages()))
					.retrieve()
					.body(ChatCompletionResponse.class);

			if (response == null || response.choices() == null || response.choices().isEmpty()
					|| response.choices().get(0).message() == null
					|| response.choices().get(0).message().content() == null) {
				throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
						"Il provider AI ha restituito una risposta non valida.");
			}

			return new ChatResponse(response.choices().get(0).message().content());
		} catch (RestClientResponseException exception) {
			logger.warn("Ollama ha risposto con lo stato HTTP {}", exception.getStatusCode());
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
					"Il provider AI non è riuscito a completare la risposta.");
		} catch (ResourceAccessException exception) {
			logger.warn("Impossibile contattare Ollama.", exception);
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
					"Impossibile contattare Ollama. Verifica che il servizio locale sia avviato.");
		}
	}
}
