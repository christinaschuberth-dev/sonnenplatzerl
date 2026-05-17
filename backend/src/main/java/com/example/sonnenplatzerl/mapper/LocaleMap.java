package com.example.sonnenplatzerl.mapper;

import com.example.sonnenplatzerl.dtos.requestDTO.PointDTO;
import com.example.sonnenplatzerl.dtos.responseDTO.CategoryResponseDTO;
import com.example.sonnenplatzerl.dtos.responseDTO.LocaleResponseDTO;
import com.example.sonnenplatzerl.entities.Locale;
import org.geolatte.geom.jts.JTS;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Polygon;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class LocaleMap {

  public LocaleResponseDTO convertToRespDTO (Locale locale){
    return new LocaleResponseDTO(
            locale.getLocaleId(),
            locale.getOsmId(),
            new PointDTO(locale.getLocation().getCoordinate().getX(), locale.getLocation().getCoordinate().getY()),
            locale.getName(),
            locale.getCity(),
            locale.getCountry(),
            locale.getPostcode(),
            locale.getStreetname(),
            locale.getCuisine(),
            locale.isWheelchair(),
            locale.isOutdoorSeating(),
            locale.getWebsiteLink(),
            locale.getEmail(),
            new CategoryResponseDTO(locale.getCategory().getCategoryId(),locale.getCategory().getName())
    );
  }

  public List<LocaleResponseDTO> convertToRespDTOList(List<Locale> localeList){
    List<LocaleResponseDTO> localDTOList = localeList
            .stream()
            .map(locale -> convertToRespDTO(locale))
            .collect(Collectors.toList());
    return localDTOList;

  }

//
//  public String localeToGeoJson(Geometry geometry) {
//    //ist es null, polygone oder mulitpolygone -> sonst error
//
//    //verarbeite wenn null -> gebe null zurück
//
//    //verarbeite wenn polygone -> in string polygon umwändeln gebe das zurück
//
//    //verarbeite wenn mulitpolygone -> in string mulipolyon gebe zurück
//
//    if (geometry == null) return null;
//    return switch (geometry.getGeometryType()) {
//      case "Polygon" -> convertPolygon((Polygon) geometry);
//      case "MultiPolygon" -> convertMultiPolygon((MultiPolygon) geometry);
//      default -> throw new IllegalArgumentException(
//              "Unsupported geometry type: " + geometry.getGeometryType());
//    };
//  }

  public String localeToGeoJson(org.geolatte.geom.Geometry geolatteGeometry) {
    if (geolatteGeometry == null) return null;

    Geometry jtsGeometry = JTS.to(geolatteGeometry); // ← geolatte → jts

    return switch (jtsGeometry.getGeometryType()) {
      case "Polygon" -> convertPolygon((Polygon) jtsGeometry);
      case "MultiPolygon" -> convertMultiPolygon((MultiPolygon) jtsGeometry);
      default -> throw new IllegalArgumentException(
              "Unsupported geometry type: " + jtsGeometry.getGeometryType());
    };
  }

  public String convertPolygon(Polygon polygon){
    Coordinate[] coordinates = polygon.getExteriorRing().getCoordinates();

    StringBuilder coordinatesString = new StringBuilder();

    for (int i = 0; i < coordinates.length; i++){
      if (i > 0) coordinatesString.append(","); //put a comma in front of every coordinate -> doesn't work at the end
      //[x,y]
      coordinatesString.append("[").append(coordinates[i].x).append(",").append(coordinates[i].y).append("]");
    }
    //GeoJSON: {"type":"Polygon","coordinates":[[[16.3,48.2],[16.4,48.3],[16.3,48.2]]]}
    return "{\"type\":\"" + polygon.getGeometryType() + "\",\"coordinates\":[[" + coordinatesString + "]]}";

  };

  public String convertMultiPolygon(MultiPolygon multiPolygon){
    StringBuilder polygonsString = new StringBuilder();

    for (int i = 0; i < multiPolygon.getNumGeometries(); i++) {

      //noramlly would give back Datatype Geometry with (Polygon) it is already casted to be a polygon Datatyp
      //same as convertPolygon
      Polygon polygon = (Polygon) multiPolygon.getGeometryN(i);

      Coordinate[] coordinates = polygon.getExteriorRing().getCoordinates();

      StringBuilder coordinatesString = new StringBuilder();

      for (int j = 0; j < coordinates.length; j++){
        if (j > 0) coordinatesString.append(",");
        //[x,y]
        coordinatesString.append("[").append(coordinates[i].x).append(",").append(coordinates[i].y).append("]");
      }

      if (i > 0) polygonsString.append(",");
      polygonsString.append("[[").append(coordinatesString).append("]]");

    }

    return "{\"type\":\"MultiPolygon\",\"coordinates\":[" + polygonsString + "]}";

  };


}
