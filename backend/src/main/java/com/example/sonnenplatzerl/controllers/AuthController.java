package com.example.sonnenplatzerl.controllers;

import com.example.sonnenplatzerl.dtos.requestDTO.AuthLoginRequestDTO;
import com.example.sonnenplatzerl.dtos.requestDTO.AuthRegisterRequestDTO;
import com.example.sonnenplatzerl.dtos.responseDTO.AuthResponseDTO;
import com.example.sonnenplatzerl.services.DefaultUserDetailsService;
import com.example.sonnenplatzerl.util.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final AuthenticationManager authenticationManager;
  private final JwtUtil jwtTokenUtil;
  private final UserDetailsService userDetailsService;
  //added by P
  private final DefaultUserDetailsService defaultUserDetailsService;

  public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtTokenUtil, UserDetailsService userDetailsService, DefaultUserDetailsService defaultUserDetailsService) {
    this.authenticationManager = authenticationManager;
    this.jwtTokenUtil = jwtTokenUtil;
    this.userDetailsService = userDetailsService;
    this.defaultUserDetailsService = defaultUserDetailsService;
  }

  @PostMapping("/login")
  public AuthResponseDTO auth(@RequestBody AuthLoginRequestDTO authLoginRequestDTO) {
    UserDetails userDetails = userDetailsService.loadUserByUsername(authLoginRequestDTO.getUsernameOrEmail());

    UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(userDetails.getUsername(), authLoginRequestDTO.getPassword());
    authenticationManager.authenticate(usernamePasswordAuthenticationToken);

    String token = jwtTokenUtil.generateToken(userDetails);
    String username = userDetails.getUsername();
    String role = userDetails.getAuthorities().stream()
            .findFirst()
            .map(a -> a.getAuthority())
            .orElse("ROLE_USER");

    return new AuthResponseDTO(token, username, role);
  }

  @PostMapping("/register")
  public ResponseEntity<String> addNewUser(@RequestBody AuthRegisterRequestDTO authRegisterRequestDTO) {
    return new ResponseEntity<>(defaultUserDetailsService.addNewUser(authRegisterRequestDTO), HttpStatus.CREATED);
  }

}
