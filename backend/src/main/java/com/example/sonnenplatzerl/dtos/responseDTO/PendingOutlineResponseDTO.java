package com.example.sonnenplatzerl.dtos.responseDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PendingOutlineResponseDTO {

    private int id;
    private int localeId;
    private String localeName;
    private String outline; // GeoJSON String

}
