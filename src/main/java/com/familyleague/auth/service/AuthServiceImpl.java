package com.familyleague.auth.service;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.familyleague.auth.dto.AuthResponse;
import com.familyleague.auth.dto.LoginRequest;
import com.familyleague.auth.dto.RegisterRequest;
import com.familyleague.common.exception.DuplicateResourceException;
import com.familyleague.security.JwtUtil;
import com.familyleague.security.entity.Role;
import com.familyleague.security.repository.RoleRepository;
import com.familyleague.user.entity.AppUser;
import com.familyleague.user.repository.UserRepository;

@Service
public class AuthServiceImpl implements AuthService {

	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;
	private final AuthenticationManager authenticationManager;

	public AuthServiceImpl(UserRepository userRepository, RoleRepository roleRepository,
			PasswordEncoder passwordEncoder, JwtUtil jwtUtil,
			AuthenticationManager authenticationManager) {
		this.userRepository = userRepository;
		this.roleRepository = roleRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtUtil = jwtUtil;
		this.authenticationManager = authenticationManager;
	}

	@Override
	@Transactional
	public AuthResponse register(RegisterRequest request) {
		if (userRepository.findByEmail(request.getEmail()).isPresent()) {
			throw new DuplicateResourceException("An account with this email already exists.");
		}

		Role userRole = roleRepository.findByCode("USER")
				.orElseThrow(() -> new IllegalStateException("USER role not found. Ensure seed data has run."));

		AppUser newUser = new AppUser(
				request.getEmail(),
				passwordEncoder.encode(request.getPassword()),
				request.getDisplayName(),
				null);
		newUser.getRoles().add(userRole);
		userRepository.save(newUser);

		String token = jwtUtil.generateToken(
				org.springframework.security.core.userdetails.User
						.withUsername(newUser.getEmail())
						.password(newUser.getPasswordHash())
						.authorities(newUser.getRoles().stream()
								.map(r -> "ROLE_" + r.getCode())
								.toArray(String[]::new))
						.build());

		return buildResponse(token, newUser);
	}

	@Override
	public AuthResponse login(LoginRequest request) {
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

		UserDetails userDetails = (UserDetails) authentication.getPrincipal();
		String token = jwtUtil.generateToken(userDetails);

		AppUser appUser = userRepository.findByEmail(request.getEmail())
				.orElseThrow();

		return buildResponse(token, appUser);
	}

	private AuthResponse buildResponse(String token, AppUser appUser) {
		Set<String> roles = appUser.getRoles().stream()
				.map(Role::getCode)
				.collect(Collectors.toSet());
		return new AuthResponse(token, appUser.getEmail(), appUser.getDisplayName(), roles);
	}
}
