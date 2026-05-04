package com.example.sonnenplatzerl.dtos.RequestDTO;

import lombok.Data;

@Data
public class AuthRegisterRequestDTO {
  private String username;
  private String email;
  private String password;

}
