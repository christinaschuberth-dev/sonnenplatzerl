package com.example.sonnenplatzerl.dtos.requestDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PersonalPinRequestDTO {
    private String pinName;
    private double lat;
    private double lng;
    private String categoryName;
}
