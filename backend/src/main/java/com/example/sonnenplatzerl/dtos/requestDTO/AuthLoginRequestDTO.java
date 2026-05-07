package com.example.sonnenplatzerl.dtos.requestDTO;

import lombok.Data;

@Data
public class AuthLoginRequestDTO {


  private String userInput; //can be email or username
  private String password;

  public String getUsernameOrEmail() {
    return userInput;
  }
}
