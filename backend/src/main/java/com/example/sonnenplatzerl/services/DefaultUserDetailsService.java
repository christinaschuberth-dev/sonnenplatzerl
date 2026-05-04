package com.example.sonnenplatzerl.services;

import com.example.sonnenplatzerl.dtos.RequestDTO.AuthRegisterRequestDTO;
import com.example.sonnenplatzerl.entities.User;
import com.example.sonnenplatzerl.mapper.UserMap;
import com.example.sonnenplatzerl.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Service
public class DefaultUserDetailsService implements UserDetailsService {

  private final UserRepository userRepository;
  private final UserMap userMap;
  private final PasswordEncoder passwordEncoder;

  public DefaultUserDetailsService(UserRepository userRepository, UserMap userMap, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.userMap = userMap;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public UserDetails loadUserByUsername(String userInput) throws UsernameNotFoundException {
    if (userInput.contains("@")){
      return userRepository.findByEmail(userInput).orElseThrow(() -> new UsernameNotFoundException("Email can't be found"));
    } else {
      return userRepository.findByUsername(userInput)
              .orElseThrow(() -> new UsernameNotFoundException("User can't be found"));
    }
  }


  public String addNewUser(AuthRegisterRequestDTO authRegisterRequestDTO) {
    User user = userMap.convertToUser(authRegisterRequestDTO);
    user.setPassword(passwordEncoder.encode(user.getPassword()));
    userRepository.save(user);

    return "user was created";
  }
}
