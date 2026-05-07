package com.example.sonnenplatzerl.dtos.responseDTO;

import com.example.sonnenplatzerl.entities.Category;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Point;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LocaleResponseDTO {

  private int localeId;
  private String osmId;
  private Point location;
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
  private Category category;

}
