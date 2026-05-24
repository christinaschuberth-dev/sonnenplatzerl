package com.example.sonnenplatzerl.services;


import com.example.sonnenplatzerl.dtos.requestDTO.PersonalPinRequestDTO;
import com.example.sonnenplatzerl.dtos.responseDTO.LocaleResponseDTO;
import com.example.sonnenplatzerl.dtos.responseDTO.PersonalPinResponseDTO;
import com.example.sonnenplatzerl.entities.Locale;
import com.example.sonnenplatzerl.entities.PersonalPin;
import com.example.sonnenplatzerl.entities.User;
import com.example.sonnenplatzerl.mapper.LocaleMap;
import com.example.sonnenplatzerl.mapper.PersonalPinMap;
import com.example.sonnenplatzerl.repositories.LocaleJpaRepository;
import com.example.sonnenplatzerl.repositories.PersonalPinJpaRepository;
import com.example.sonnenplatzerl.repositories.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final LocaleJpaRepository localeRepository;
    private final PersonalPinJpaRepository personalPinJpaRepository;
    private final LocaleMap localeMapper;
    private final PersonalPinMap personalPinMapper;

    public UserService(UserRepository userRepository, LocaleJpaRepository localeRepository, PersonalPinJpaRepository personalPinJpaRepository, LocaleMap localeMapper, PersonalPinMap personalPinMapper) {
        this.userRepository = userRepository;
        this.localeRepository = localeRepository;
        this.personalPinJpaRepository = personalPinJpaRepository;
        this.localeMapper = localeMapper;
        this.personalPinMapper = personalPinMapper;
    }

    private User getCurrentUser() {
        // get username from SecurityContext (Spring Security saves it there automatically at Login)
        // getName() returns username which JWT contains;
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username).orElseThrow();
    }

    public List<LocaleResponseDTO> getFavorites() {
        return localeMapper.convertToRespDTOList(getCurrentUser().getFavLocales());
    }

    public void addFavorite(int localeId) {
        User user = getCurrentUser();
        Locale locale = localeRepository.findById(localeId).orElseThrow(); //orElseThrow() is necessary because Optional is returned;
        user.getFavLocales().add(locale);
        userRepository.save(user);
    }

    public void removeFavorite(int localeId) {
        User user = getCurrentUser();
        user.getFavLocales().removeIf(l -> l.getLocaleId() == localeId);
        userRepository.save(user);
    }

    public boolean isFavorite(int localeId) {
        return getCurrentUser().getFavLocales()
                .stream()
                .anyMatch(l -> l.getLocaleId() == localeId);
    }

    public void addPin (PersonalPinRequestDTO personalPinRequestDTO) {
        User user = getCurrentUser();
        PersonalPin newPin = personalPinMapper.convertToPersonalPin(personalPinRequestDTO, user);
        personalPinJpaRepository.save(newPin);
    }

    public List<PersonalPinResponseDTO> getPins() {
        return personalPinMapper.convertToRespDTOList(getCurrentUser().getPersonalPins());

    }

    public void deletePin(int pinId) {
        personalPinJpaRepository.deleteById(pinId);
    }

    public void updatePin(int pinId, PersonalPinRequestDTO personalPinRequestDTO) {
        PersonalPin pin = personalPinJpaRepository.findById(pinId).orElseThrow();
        PersonalPin updatedPin = personalPinMapper.convertToPersonalPin(personalPinRequestDTO, getCurrentUser());
        updatedPin.setPinId(pinId);
        personalPinJpaRepository.save(updatedPin);
    }
}

