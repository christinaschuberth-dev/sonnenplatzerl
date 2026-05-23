package com.example.sonnenplatzerl.dtos.requestDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PersonalPinRequestDTO {
    @NotBlank
    private String pinName;
    @NotNull
    private double lat;
    @NotNull
    private double lng;
    private String categoryName;
}
