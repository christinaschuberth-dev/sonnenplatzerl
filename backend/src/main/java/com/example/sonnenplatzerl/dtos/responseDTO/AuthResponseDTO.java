package com.example.sonnenplatzerl.dtos.responseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponseDTO {
  private String jwt;
  private String username;
  private String role;
}
