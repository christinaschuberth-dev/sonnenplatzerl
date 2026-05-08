package com.example.sonnenplatzerl.dtos.responseDTO;

import com.example.sonnenplatzerl.entities.Locale;
import com.example.sonnenplatzerl.entities.PersonalPin;
import jakarta.persistence.Column;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CategoryResponseDTO {

  private int categoryId;
  private String name;
}
