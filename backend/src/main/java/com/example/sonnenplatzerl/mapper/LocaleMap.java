package com.example.sonnenplatzerl.mapper;

import com.example.sonnenplatzerl.dtos.requestDTO.PointDTO;
import com.example.sonnenplatzerl.dtos.responseDTO.CategoryResponseDTO;
import com.example.sonnenplatzerl.dtos.responseDTO.LocaleResponseDTO;
import com.example.sonnenplatzerl.entities.Locale;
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
}
