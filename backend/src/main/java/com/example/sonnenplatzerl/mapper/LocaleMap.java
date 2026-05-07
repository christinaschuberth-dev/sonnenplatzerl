package com.example.sonnenplatzerl.mapper;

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
            locale.getLocation(),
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
            locale.getCategory()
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
