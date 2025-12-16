package com.service.securetask.controller;

import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.service.securetask.config.SecurityConfig;
import com.service.securetask.dto.LoginRequest;
import com.service.securetask.dto.LoginResponse;
import com.service.securetask.dto.RefreshResponse;
import com.service.securetask.dto.RegisterRequest;
import com.service.securetask.entity.RefreshToken;
import com.service.securetask.entity.Role;
import com.service.securetask.entity.User;
import com.service.securetask.repository.RoleRepository;
import com.service.securetask.repository.UserRepository;
import com.service.securetask.serviceImpl.JwtService;
import com.service.securetask.serviceImpl.RefreshTokenService;

import jakarta.servlet.http.Cookie;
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

	public AuthController(AuthenticationManager authenticationManager, JwtService jwtService,
			RefreshTokenService refreshTokenService, UserRepository userRepository, RoleRepository roleRepository, SecurityConfig securityConfig) {
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.refreshTokenService = refreshTokenService;
		this.userRepository = userRepository;
		this.roleRepository = roleRepository;
		this.securityConfig = securityConfig;
	}

	@PostMapping("/login")
	public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request, HttpServletResponse response) {

		Authentication authentication = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.getUserName(), request.getPassword()));

		UserDetails userDetails = (UserDetails) authentication.getPrincipal();

		String accessToken = jwtService.generateToken(userDetails);

		RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getUsername());

		Cookie cookie = new Cookie("refreshToken", refreshToken.getToken());
		cookie.setHttpOnly(true);
		cookie.setSecure(true);
		cookie.setPath("/auth/refresh");
		cookie.setMaxAge(7 * 24 * 60 * 60);

		response.addCookie(cookie);

		return ResponseEntity.ok(new LoginResponse(accessToken));
	}

	@PostMapping("/refresh")
	public ResponseEntity<RefreshResponse> refresh(@CookieValue(name = "refreshToken", required = false) String token) {

		if (token == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		RefreshToken refreshToken = refreshTokenService.findByToken(token).map(refreshTokenService::verifyExpiration)
				.orElseThrow(() -> new RuntimeException("Invalid refresh token"));

		User user = refreshToken.getUser();

		UserDetails userDetails = new org.springframework.security.core.userdetails.User(user.getUserName(),
				user.getPassword(),
				user.getRoles().stream().map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName())).toList());

		String newAccessToken = jwtService.generateToken(userDetails);

		return ResponseEntity.ok(new RefreshResponse(newAccessToken));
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
	public ResponseEntity<String> register(@RequestBody RegisterRequest request) {

	    if (userRepository.existsByUserName(request.userName())) {
	        return ResponseEntity.badRequest().body("Username already exists");
	    }

	    Role userRole = roleRepository.findByName("ROLE_USER")
	            .orElseThrow(() -> new RuntimeException("Default role not found"));

	    User user = new User();
	    user.setUserName(request.userName());
	    user.setPassword(securityConfig.passwordEncoder().encode(request.password()));
	    user.setEnabled(true);
	    user.setRoles(Set.of(userRole));

	    userRepository.save(user);

	    return ResponseEntity.ok("User registered successfully");
	}


}
