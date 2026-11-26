package it.lucai.chatbackend;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ChatController.class)
class ChatControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ChatService chatService;

	@Test
	void acceptsConversationAndReturnsAiReply() throws Exception {
		when(chatService.reply(any(ChatRequest.class))).thenReturn(new ChatResponse("Ciao!"));

		mockMvc.perform(post("/api/chat")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"messages":[{"role":"user","content":"Ciao"}]}
						"""))
				.andExpect(status().isOk())
				.andExpect(content().string("{\"reply\":\"Ciao!\"}"));

		verify(chatService).reply(any(ChatRequest.class));
	}

	@Test
	void rejectsConversationWithAssistantAsLastMessage() throws Exception {
		mockMvc.perform(post("/api/chat")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"messages":[{"role":"assistant","content":"Ciao"}]}
						"""))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(chatService);
	}
}
