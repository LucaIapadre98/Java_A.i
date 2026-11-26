package it.lucai.chatbackend;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChatRequest(
		@NotEmpty @Size(max = 40) List<@Valid Message> messages) {

	public record Message(
			@NotBlank @Pattern(regexp = "user|assistant") String role,
			@NotBlank @Size(max = 8000) String content) {
	}
}
