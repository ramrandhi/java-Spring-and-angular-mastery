package com.service.securetask.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.service.securetask.entity.RefreshToken;
import com.service.securetask.entity.User;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

	Optional<RefreshToken> findByToken(String token);

	void deleteByUser(User user);

	List<RefreshToken> findAllByUserAndRevokedFalse(User user);
}
