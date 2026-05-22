package com.example.sonnenplatzerl.controllers;

import com.example.sonnenplatzerl.dtos.requestDTO.PersonalPinRequestDTO;
import com.example.sonnenplatzerl.dtos.responseDTO.LocaleResponseDTO;
import com.example.sonnenplatzerl.services.UserService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // return favorites of logged-in User
    @GetMapping("/favorites")
    public ResponseEntity<List<LocaleResponseDTO>> getFavorites() {
        return new ResponseEntity<>(userService.getFavorites(), HttpStatus.OK);
    }

    // add favorite
    @PostMapping("/favorites/{localeId}")
    public ResponseEntity<Void> addFavorite(@PathVariable int localeId) {
        userService.addFavorite(localeId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    // remove favorite
    @DeleteMapping("/favorites/{localeId}")
    public ResponseEntity<Void> removeFavorite(@PathVariable int localeId) {
        userService.removeFavorite(localeId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    // check if locale is favorite
    @GetMapping("/favorites/{localeId}")
    public ResponseEntity<Boolean> isFavorite(@PathVariable int localeId) {
        return new ResponseEntity<>(userService.isFavorite(localeId), HttpStatus.OK);
    }

    //save personal pin
    @PostMapping("/personalPin")
    public ResponseEntity<Void> addPersonalPin(@RequestBody PersonalPinRequestDTO personalPinRequestDTO) {
        userService.addPin(personalPinRequestDTO);
        return new ResponseEntity<>(HttpStatus.OK);
    } //TODO: @Valid ergänzen (hier und auch im DTO!)

}
