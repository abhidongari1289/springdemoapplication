package com.familyleague.user.service;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.familyleague.user.repository.UserRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

	private final UserRepository userRepository;

	public UserDetailsServiceImpl(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		return userRepository.findByEmail(email)
				.map(appUser -> {
					Set<SimpleGrantedAuthority> authorities = appUser.getRoles().stream()
							.map(role -> new SimpleGrantedAuthority("ROLE_" + role.getCode()))
							.collect(Collectors.toSet());
					return new User(appUser.getEmail(), appUser.getPasswordHash(), authorities);
				})
				.orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
	}
}
