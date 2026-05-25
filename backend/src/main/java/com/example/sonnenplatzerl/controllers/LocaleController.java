package com.example.sonnenplatzerl.controllers;

import com.example.sonnenplatzerl.dtos.requestDTO.OutlineRequestDTO;
import com.example.sonnenplatzerl.dtos.responseDTO.LocaleOutlineDTO;
import com.example.sonnenplatzerl.dtos.responseDTO.LocaleResponseDTO;
import com.example.sonnenplatzerl.services.LocaleService;
import lombok.extern.slf4j.Slf4j;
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
  public ResponseEntity<List<LocaleResponseDTO>> getLocaleList(
          @RequestParam String swLngStr,
          @RequestParam String swLatStr,
          @RequestParam String neLngStr,
          @RequestParam String neLatStr,
          @RequestParam(defaultValue = "30") int limit) {
    return new ResponseEntity<>(localeService.getLocaleList(swLngStr, swLatStr, neLngStr, neLatStr, limit), HttpStatus.OK);
  }

  @GetMapping("/category")
  @ResponseBody
  public ResponseEntity<List<LocaleResponseDTO>> getLocaleListFromCategory(
          @RequestParam String swLngStr,
          @RequestParam String swLatStr,
          @RequestParam String neLngStr,
          @RequestParam String neLatStr,
          @RequestParam String category){
    return new ResponseEntity<>(localeService.getLocaleListFromCategory(swLngStr, swLatStr, neLngStr, neLatStr, category) , HttpStatus.OK);
  }

  @GetMapping("/search")
  public ResponseEntity<List<LocaleResponseDTO>> searchByName(@RequestParam String name){
    return new ResponseEntity<>(localeService.searchByName(name) , HttpStatus.OK);
  }

  @GetMapping("/outlines")
  public ResponseEntity<List<LocaleOutlineDTO>> getLocaleOutlineList(@RequestParam List<Integer> idList){ //locale ids // either one or all ids
    return new ResponseEntity<>(localeService.getLocaleOutlineList(idList), HttpStatus.OK);
  }

  @PutMapping("/{localeId}/outline")
  public ResponseEntity<Void> submitOutline(@PathVariable int localeId, @RequestBody OutlineRequestDTO outlineRequestDTO) {
    localeService.submitOutline(localeId, outlineRequestDTO);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
