package com.example.sonnenplatzerl.controllers;

import com.example.sonnenplatzerl.dtos.requestDTO.OutlineRequestDTO;
import com.example.sonnenplatzerl.dtos.responseDTO.LocaleOutlineDTO;
import com.example.sonnenplatzerl.dtos.responseDTO.LocaleResponseDTO;
import com.example.sonnenplatzerl.dtos.requestDTO.BoundingboxRequestDTO;
import com.example.sonnenplatzerl.interfaces.LocaleOutline;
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
  public ResponseEntity<List<LocaleResponseDTO>> getLocaleList(@RequestParam String swLngStr, @RequestParam String swLatStr, @RequestParam String neLngStr, @RequestParam String neLatStr){
    return new ResponseEntity<>(localeService.getLocaleList(swLngStr, swLatStr, neLngStr, neLatStr), HttpStatus.OK);
  }

  @GetMapping("/outlines")
  public ResponseEntity<List<LocaleOutlineDTO>> getLocaleOutlineList(@RequestParam List<Integer> idList){ //locale ids // either one or all ids
    return new ResponseEntity<>(localeService.getLocaleOutlineList(idList), HttpStatus.OK);
  }

  @PutMapping("/{localeId}/outline")
  public ResponseEntity<Void> updateOutline(@PathVariable int localeId, @RequestBody OutlineRequestDTO outlineRequestDTO) {
    localeService.updateOutline(localeId, outlineRequestDTO);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
