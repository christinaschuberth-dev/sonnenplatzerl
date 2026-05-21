package com.example.sonnenplatzerl.dtos.requestDTO;

import com.example.sonnenplatzerl.entities.Category;
import com.example.sonnenplatzerl.entities.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.locationtech.jts.geom.Point;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PersonalPinRequestDTO {
    private String pinName;
    private double lat;
    private double lng;
    private Category pinCategory;
    
}
