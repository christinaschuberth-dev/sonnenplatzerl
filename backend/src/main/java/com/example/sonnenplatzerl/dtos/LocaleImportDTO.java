package com.example.sonnenplatzerl.dtos;

import lombok.*;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Point;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LocaleImportDTO {

    private String osmId;
    private Point location;
    private Geometry outline;
    private String name;
    private String city;
    private String country;
    private String postcode;
    private String streetname;
    private String cuisine;
    private boolean wheelchair;
    private boolean outdoorSeating;
    private String websiteLink;
    private String email;
    private String categoryName;
}
