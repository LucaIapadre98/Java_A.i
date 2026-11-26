package it.lucai.chatbackend;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "http://localhost:5173")
public class ChatController {

	private final ChatService chatService;

	public ChatController(ChatService chatService) {
		this.chatService = chatService;
	}

	@PostMapping
	public ChatResponse reply(@Valid @RequestBody ChatRequest request) {
		var lastMessage = request.messages().get(request.messages().size() - 1);
		if (!"user".equals(lastMessage.role())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'ultimo messaggio deve essere dell'utente.");
		}

		return chatService.reply(request);
	}
}
