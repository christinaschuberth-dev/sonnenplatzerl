package com.example.sonnenplatzerl.controllers;

import com.example.sonnenplatzerl.dtos.responseDTO.LocaleResponseDTO;
import com.example.sonnenplatzerl.dtos.requestDTO.BoundingboxRequestDTO;
import com.example.sonnenplatzerl.services.LocaleService;
import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;
import org.geolatte.geom.Polygon;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/locale")
public class LocaleController {

  private final LocaleService localeService;

  public LocaleController(LocaleService localeService) {
    this.localeService = localeService;
  }

  @GetMapping
  @ResponseBody
  //ResponseEntity List
  public ResponseEntity<List<LocaleResponseDTO>> getLocaleList(@RequestParam String swLngStr, @RequestParam String swLatStr, @RequestParam String neLngStr, @RequestParam String neLatStr ){
    return new ResponseEntity<>(localeService.getLocaleList(swLngStr, swLatStr, neLngStr, neLatStr), HttpStatus.OK);
//    System.out.println(swLngStr);
//    System.out.println(swLatStr);
//    System.out.println(neLngStr);
//    System.out.println(neLatStr);
//    return new ResponseEntity<>("hello", HttpStatus.OK);
  }
}
