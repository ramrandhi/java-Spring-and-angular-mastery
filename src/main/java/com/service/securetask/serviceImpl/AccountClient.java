package com.service.securetask.serviceImpl;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.service.securetask.dto.CreateAccountRequest;

@Service
public class AccountClient {

	private final WebClient webClient;

	public AccountClient(WebClient webClient) {
		this.webClient = webClient;
	}

	public void createAccount(Long userId) {
		webClient.post().uri("http://localhost:8081/api/accounts").bodyValue(new CreateAccountRequest(userId))
				.retrieve()
				.onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
						response -> response.bodyToMono(String.class).map(RuntimeException::new))
				.toBodilessEntity().block();
	}
}
