package com.example.sonnenplatzerl.dtos.requestDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class OutlineRequestDTO {
    private String type;
    private double[][][] coordinates;   //GeoJSON structure for polygone

}
