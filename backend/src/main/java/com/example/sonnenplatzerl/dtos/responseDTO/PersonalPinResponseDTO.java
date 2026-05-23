package com.example.sonnenplatzerl.dtos.responseDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PersonalPinResponseDTO {

    private int pinId;
    private String pinName;
    private double lat;
    private double lng;
    private String pinCategory;
}
