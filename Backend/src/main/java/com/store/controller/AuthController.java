package com.store.controller;

import com.store.dto.AuthResponseDTO;
import com.store.dto.LoginRequestDTO;
import com.store.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;
	
	public AuthController(AuthService authService) { this.authService = authService; }

	@PostMapping("/login")
	public AuthResponseDTO login(@Valid @RequestBody LoginRequestDTO request) {

		return authService.login(request);
	}
}