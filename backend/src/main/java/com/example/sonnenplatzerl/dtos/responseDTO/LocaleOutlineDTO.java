package com.example.sonnenplatzerl.dtos.responseDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LocaleOutlineDTO {

  private int id;
  private String outline;
  private Double centerLat;
  private Double centerLng;
}
