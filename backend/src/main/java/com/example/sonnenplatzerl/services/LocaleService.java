package com.example.sonnenplatzerl.services;

import com.example.sonnenplatzerl.dtos.requestDTO.OutlineRequestDTO;
import com.example.sonnenplatzerl.dtos.responseDTO.LocaleOutlineDTO;
import com.example.sonnenplatzerl.dtos.responseDTO.LocaleResponseDTO;
import com.example.sonnenplatzerl.entities.Locale;
import com.example.sonnenplatzerl.entities.PendingOutline;
import com.example.sonnenplatzerl.enums.OutlineStatus;
import com.example.sonnenplatzerl.mapper.LocaleMap;
import com.example.sonnenplatzerl.repositories.LocaleJpaRepository;
import com.example.sonnenplatzerl.repositories.PendingOutlineJpaRepository;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LocaleService {

  private final LocaleJpaRepository localeRepository;
  private final LocaleMap localeMapper;
  private final PendingOutlineJpaRepository pendingOutlineJpaRepository;

  public LocaleService(LocaleJpaRepository localeRepository, LocaleMap localeMapper, PendingOutlineJpaRepository pendingOutlineJpaRepository) {
    this.localeRepository = localeRepository;
    this.localeMapper = localeMapper;
    this.pendingOutlineJpaRepository = pendingOutlineJpaRepository;
  }

  public List<LocaleResponseDTO> getLocaleList(String swLngStr, String swLatStr, String neLngStr, String neLatStr)  {
    double swLng = Double.parseDouble(swLngStr);
    double swLat = Double.parseDouble(swLatStr);
    double neLng = Double.parseDouble(neLngStr);
    double neLat = Double.parseDouble(neLatStr);

    List<Locale> localeList = localeRepository.findWithinBounds(swLng, swLat, neLng, neLat);

    List<LocaleResponseDTO> localeResponseDTOList = localeMapper.convertToRespDTOList(localeList);

    return localeResponseDTOList;
  };

  public List<LocaleResponseDTO>  getLocaleListFromCategory(String swLngStr, String swLatStr, String neLngStr, String neLatStr, String category){
    double swLng = Double.parseDouble(swLngStr);
    double swLat = Double.parseDouble(swLatStr);
    double neLng = Double.parseDouble(neLngStr);
    double neLat = Double.parseDouble(neLatStr);

    List<Locale> localeList = localeRepository.findWithinBoundsByCategory(swLng, swLat, neLng, neLat, category);

    List<LocaleResponseDTO> localeResponseDTOList = localeMapper.convertToRespDTOList(localeList);
    return localeResponseDTOList;
  };

  public List<LocaleResponseDTO> searchByName(String name){

    List<Locale> localeList = localeRepository.findByPartialName(name);

    List<LocaleResponseDTO> localeResponseDTOList = localeMapper.convertToRespDTOList(localeList);
    return localeResponseDTOList;

  }




  public List<LocaleOutlineDTO> getLocaleOutlineList(List<Integer> idList) {

    return localeRepository.findOutlinesByIds(idList) //get all Outline elements
            .stream()
            .map(locale -> new LocaleOutlineDTO(
                    locale.getLocaleId(),
                    localeMapper.localeToGeoJson(locale.getOutline()) //either give back null for no outline element or the String of Polygon or Multipolygon
            ))
            .toList(); //give back DTOList with geoJSON format
  };

  public void submitOutline(int localeId, OutlineRequestDTO outlineRequestDTO) {
    try {
      Locale locale = localeRepository.findById(localeId).orElseThrow();

      GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

      double[][] rawCoords = outlineRequestDTO.getCoordinates()[0];
      Coordinate[] coords = new Coordinate[rawCoords.length];

      for (int i = 0; i < rawCoords.length; i++) {
        coords[i] = new Coordinate(rawCoords[i][0], rawCoords[i][1]);
      }

      Geometry polygon = geometryFactory.createPolygon(coords);
      polygon.setSRID(4326);

      PendingOutline pendingOutline = new PendingOutline();
      pendingOutline.setLocale(locale);
      pendingOutline.setOutline(polygon);
      pendingOutline.setStatus(OutlineStatus.PENDING);

      pendingOutlineJpaRepository.save(pendingOutline);

    } catch (Exception e) {
      throw new RuntimeException("Fehler beim Speichern: " + e.getMessage());
    }
  }
}
