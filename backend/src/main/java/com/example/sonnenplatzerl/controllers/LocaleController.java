package com.example.sonnenplatzerl.controllers;

import com.example.sonnenplatzerl.dtos.responseDTO.LocaleResponseDTO;
import com.example.sonnenplatzerl.dtos.requestDTO.BoundingboxRequestDTO;
import com.example.sonnenplatzerl.services.LocaleService;
import org.geolatte.geom.Polygon;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locale")
public class LocaleController {

  private final LocaleService localeService;

  public LocaleController(LocaleService localeService) {
    this.localeService = localeService;
  }

  @PostMapping()
  public ResponseEntity<List<?>> getLocaleList(@RequestBody BoundingboxRequestDTO boundingBox){
    return new ResponseEntity<>(localeService.getLocaleList(boundingBox), HttpStatus.OK);
  }
}
