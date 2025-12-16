package com.service.securetask.serviceImpl;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.service.securetask.entity.RefreshToken;
import com.service.securetask.entity.User;
import com.service.securetask.repository.RefreshTokenRepository;
import com.service.securetask.repository.UserRepository;

@Service
public class RefreshTokenService {

	private static final long REFRESH_TOKEN_DURATION_MS = 7 * 24 * 60 * 60 * 1000;

	private final RefreshTokenRepository refreshTokenRepository;
	private final UserRepository userRepository;

	public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, UserRepository userRepository) {
		this.refreshTokenRepository = refreshTokenRepository;
		this.userRepository = userRepository;
	}

	public RefreshToken createRefreshToken(String username) {
		User user = userRepository.findByUserName(username).orElseThrow(() -> new RuntimeException("User not found"));

		RefreshToken refreshToken = new RefreshToken();
		refreshToken.setUser(user);
		refreshToken.setExpiryDate(Instant.now().plusMillis(REFRESH_TOKEN_DURATION_MS));
		refreshToken.setToken(UUID.randomUUID().toString());

		return refreshTokenRepository.save(refreshToken);
	}

	public RefreshToken verifyExpiration(RefreshToken token) {
		if (token.isExpired()) {
			refreshTokenRepository.delete(token);
			throw new RuntimeException("Refresh token expired");
		}
		return token;
	}

	public Optional<RefreshToken> findByToken(String token) {
		return refreshTokenRepository.findByToken(token);
	}

	public void deleteByToken(String token) {
		refreshTokenRepository.findByToken(token).ifPresent(refreshTokenRepository::delete);
	}

	public void deleteByUser(User user) {
		refreshTokenRepository.deleteByUser(user);
	}
}
