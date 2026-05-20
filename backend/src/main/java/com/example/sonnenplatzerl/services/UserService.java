package com.example.sonnenplatzerl.services;


import com.example.sonnenplatzerl.dtos.responseDTO.LocaleResponseDTO;
import com.example.sonnenplatzerl.entities.Locale;
import com.example.sonnenplatzerl.entities.User;
import com.example.sonnenplatzerl.mapper.LocaleMap;
import com.example.sonnenplatzerl.repositories.LocaleJpaRepository;
import com.example.sonnenplatzerl.repositories.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final LocaleJpaRepository localeRepository;
    private final LocaleMap localeMapper;

    public UserService(UserRepository userRepository, LocaleJpaRepository localeRepository, LocaleMap localeMapper) {
        this.userRepository = userRepository;
        this.localeRepository = localeRepository;
        this.localeMapper = localeMapper;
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
}

