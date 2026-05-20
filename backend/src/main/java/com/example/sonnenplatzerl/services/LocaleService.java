package com.example.sonnenplatzerl.services;

import com.example.sonnenplatzerl.dtos.responseDTO.LocaleOutlineDTO;
import com.example.sonnenplatzerl.dtos.responseDTO.LocaleResponseDTO;
import com.example.sonnenplatzerl.entities.Locale;
import com.example.sonnenplatzerl.mapper.LocaleMap;
import com.example.sonnenplatzerl.repositories.LocaleJpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LocaleService {

  private final LocaleJpaRepository localeRepository;
  private final LocaleMap localeMapper;

  public LocaleService(LocaleJpaRepository localeRepository, LocaleMap localeMapper) {
    this.localeRepository = localeRepository;
    this.localeMapper = localeMapper;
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

}
