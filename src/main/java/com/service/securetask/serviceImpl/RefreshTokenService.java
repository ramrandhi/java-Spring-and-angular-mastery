package com.service.securetask.serviceImpl;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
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
	
	public RefreshToken createRefreshToken(User user) {
        RefreshToken token = new RefreshToken();
        token.setUser(user);
        token.setToken(UUID.randomUUID().toString());
        token.setExpiryDate(Instant.now().plus(7, ChronoUnit.DAYS));
        token.setRevoked(false);
        token.setCreatedAt(Instant.now());
        return refreshTokenRepository.save(token);
    }

    public RefreshToken rotateRefreshToken(String oldToken) {

        RefreshToken storedToken = refreshTokenRepository
                .findByToken(oldToken)
                .orElseThrow(() ->
                        new RuntimeException("Invalid refresh token"));

        if (storedToken.isRevoked()) {
            revokeAllTokensForUser(storedToken.getUser());
            throw new RuntimeException("Refresh token reuse detected");
        }

        if (storedToken.getExpiryDate().isBefore(Instant.now())) {
            throw new RuntimeException("Refresh token expired");
        }

        storedToken.setRevoked(true);
        refreshTokenRepository.save(storedToken);

        return createRefreshToken(storedToken.getUser());
    }

    public void revokeAllTokensForUser(User user) {
        List<RefreshToken> tokens =
                refreshTokenRepository.findAllByUserAndRevokedFalse(user);

        tokens.forEach(token -> token.setRevoked(true));
        refreshTokenRepository.saveAll(tokens);
    }
}
