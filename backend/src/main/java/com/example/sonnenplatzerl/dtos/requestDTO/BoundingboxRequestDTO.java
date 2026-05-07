package com.example.sonnenplatzerl.dtos.requestDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.locationtech.jts.geom.Point;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BoundingboxRequestDTO {
  private PointDTO sw; //x long, y lat
  private PointDTO ne;
}