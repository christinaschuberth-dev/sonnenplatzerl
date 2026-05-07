package com.example.sonnenplatzerl.services;

import com.example.sonnenplatzerl.dtos.responseDTO.LocaleResponseDTO;
import com.example.sonnenplatzerl.dtos.requestDTO.BoundingboxRequestDTO;
import com.example.sonnenplatzerl.entities.Locale;
import com.example.sonnenplatzerl.mapper.LocaleMap;
import com.example.sonnenplatzerl.repositories.LocaleJpaRepository;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LocaleService {

  private final LocaleJpaRepository localeRepository;
  private final LocaleMap localeMap;

  public LocaleService(LocaleJpaRepository localeRepository, LocaleMap localeMap) {
    this.localeRepository = localeRepository;
    this.localeMap = localeMap;
  }

  public List<LocaleResponseDTO> getLocaleList(BoundingboxRequestDTO boundingBox) {
//    GeometryFactory factory = new GeometryFactory();
//    Point sw = factory.createPoint(new Coordinate(boundingBox.getSw().getLng(), boundingBox.getSw().getLat()));
//    Point ne = factory.createPoint(new Coordinate(boundingBox.getNe().getLng(), boundingBox.getNe().getLat()));

    List<Locale> localeList = localeRepository.findWithinBounds(boundingBox.getSw().getLng(), boundingBox.getSw().getLat(),boundingBox.getNe().getLng(), boundingBox.getNe().getLat());

    List<LocaleResponseDTO> localeResponseDTOList = localeMap.convertToRespDTOList(localeList);
    return localeResponseDTOList;
  }
}
