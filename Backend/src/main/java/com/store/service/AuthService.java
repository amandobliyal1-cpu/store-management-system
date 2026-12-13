package com.store.service;

import com.store.dto.AuthResponseDTO;
import com.store.dto.LoginRequestDTO;
import com.store.entity.User;
import com.store.repository.UserRepository;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;





@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            CustomUserDetailsService userDetailsService,
            UserRepository userRepository,
            JwtService jwtService) {

        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

   public AuthResponseDTO login(LoginRequestDTO request) {

    try {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

    } catch (AuthenticationException ex) {
        throw new BadCredentialsException("Invalid username or password");
    }

    User user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() ->
                    new BadCredentialsException("Invalid username or password")
            );

    UserDetails userDetails =
            userDetailsService.loadUserByUsername(user.getUsername());

    String token = jwtService.generateToken(userDetails);

    return new AuthResponseDTO(
            token,
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getRole()
    );
}


}