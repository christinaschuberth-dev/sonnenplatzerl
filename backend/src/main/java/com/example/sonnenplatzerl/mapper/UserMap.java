package com.example.sonnenplatzerl.mapper;

import com.example.sonnenplatzerl.dtos.RequestDTO.AuthRegisterRequestDTO;
import com.example.sonnenplatzerl.entities.User;
import org.springframework.stereotype.Component;

@Component
public class UserMap {

  public User convertToUser(AuthRegisterRequestDTO authRegisterRequestDTO){
    User user = new User(
            authRegisterRequestDTO.getUsername(),
            authRegisterRequestDTO.getEmail(),
            authRegisterRequestDTO.getPassword()
    );
    return user;
  }
}
