package com.service.securetask.controller;

import java.util.Map;
import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.service.securetask.config.SecurityConfig;
import com.service.securetask.dto.LoginRequest;
import com.service.securetask.dto.LoginResponse;
import com.service.securetask.dto.RegisterRequest;
import com.service.securetask.entity.CustomUserDetails;
import com.service.securetask.entity.RefreshToken;
import com.service.securetask.entity.Role;
import com.service.securetask.entity.User;
import com.service.securetask.repository.RoleRepository;
import com.service.securetask.repository.UserRepository;
import com.service.securetask.serviceImpl.AccountClient;
import com.service.securetask.serviceImpl.JwtService;
import com.service.securetask.serviceImpl.RefreshTokenService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/auth")
public class AuthController {
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final RefreshTokenService refreshTokenService;
	private UserRepository userRepository;
	private RoleRepository roleRepository;
	private SecurityConfig securityConfig;
	private AccountClient accountClient;

	public AuthController(AuthenticationManager authenticationManager, JwtService jwtService,
			RefreshTokenService refreshTokenService, UserRepository userRepository, RoleRepository roleRepository,
			SecurityConfig securityConfig, AccountClient accountClient) {
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.refreshTokenService = refreshTokenService;
		this.userRepository = userRepository;
		this.roleRepository = roleRepository;
		this.securityConfig = securityConfig;
		this.accountClient = accountClient;
	}

	@PostMapping("/login")
	public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request, HttpServletResponse response) {

		Authentication authentication = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.getUserName(), request.getPassword()));

		CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

		User user = userDetails.getUser();

		String accessToken = jwtService.generateAccessToken(user);

		RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

		Cookie cookie = new Cookie("refreshToken", refreshToken.getToken());
		cookie.setHttpOnly(true);
		cookie.setSecure(true);
		cookie.setPath("/auth/refresh");
		cookie.setMaxAge(7 * 24 * 60 * 60);

		response.addCookie(cookie);

		return ResponseEntity.ok(new LoginResponse(accessToken));
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(@CookieValue(name = "refreshToken", required = false) String token,
			HttpServletResponse response) {

		if (token != null) {
			refreshTokenService.deleteByToken(token);
		}

		Cookie cookie = new Cookie("refreshToken", null);
		cookie.setHttpOnly(true);
		cookie.setSecure(true);
		cookie.setPath("/auth/refresh");
		cookie.setMaxAge(0); // delete cookie

		response.addCookie(cookie);

		return ResponseEntity.ok().build();
	}

	@PostMapping("/register")
	public ResponseEntity<Map<String, String>> register(@RequestBody RegisterRequest request) {

		if (userRepository.existsByUserName(request.userName())) {
			return ResponseEntity.badRequest().body(Map.of("message", "User registered successfully"));
		}

		Role userRole = roleRepository.findByName("ROLE_USER")
				.orElseThrow(() -> new RuntimeException("Default role not found"));

		User user = new User();
		user.setUserName(request.userName());
		user.setPassword(securityConfig.passwordEncoder().encode(request.password()));
		user.setEnabled(true);
		user.setRoles(Set.of(userRole));

		userRepository.save(user);
		
		try {
	        accountClient.createAccount(user.getId());
	    } catch (Exception ex) {
	        userRepository.delete(user); // compensation
	        throw new RuntimeException("Account creation failed", ex);
	    }

		return ResponseEntity.ok(Map.of("message", "User registered successfully"));
	}

	@PostMapping(value = "/refresh")
	public ResponseEntity<LoginResponse> refresh(HttpServletRequest request, HttpServletResponse response) {
		String oldRefreshToken = extractOldRefreshToken(request);
		RefreshToken newRefreshToken = refreshTokenService.rotateRefreshToken(oldRefreshToken);
		String newAccessToken = jwtService.generateAccessToken(newRefreshToken.getUser());
		return ResponseEntity.ok(new LoginResponse(newAccessToken));
	}

	private String extractOldRefreshToken(HttpServletRequest request) {
		if (request.getCookies() == null)
			return null;

		for (Cookie cookie : request.getCookies()) {
			if ("refreshToken".equals(cookie.getName())) {
				return cookie.getValue();
			}
		}
		return null;
	}

}
