package com.example.sonnenplatzerl.mapper;

import com.example.sonnenplatzerl.dtos.requestDTO.PersonalPinRequestDTO;
import com.example.sonnenplatzerl.dtos.responseDTO.PersonalPinResponseDTO;
import com.example.sonnenplatzerl.entities.Category;
import com.example.sonnenplatzerl.entities.PersonalPin;
import com.example.sonnenplatzerl.entities.User;
import com.example.sonnenplatzerl.repositories.CategoryJpaRepository;
import com.example.sonnenplatzerl.repositories.PersonalPinJpaRepository;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
public class PersonalPinMap {

    private final CategoryJpaRepository categoryJpaRepository;
    private final PersonalPinJpaRepository personalPinJpaRepository;
    public PersonalPinMap(CategoryJpaRepository categoryJpaRepository, PersonalPinJpaRepository personalPinJpaRepository) {
        this.categoryJpaRepository = categoryJpaRepository;
        this.personalPinJpaRepository = personalPinJpaRepository;
    }

    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    public PersonalPin convertToPersonalPin (PersonalPinRequestDTO personalPinRequestDTO, User user) {
        PersonalPin pin = new PersonalPin();

        Point point = geometryFactory.createPoint(new Coordinate(personalPinRequestDTO.getLng(), personalPinRequestDTO.getLat()));

        Category category = categoryJpaRepository.findByName(personalPinRequestDTO.getCategoryName()).orElseThrow();


        pin.setPinName(personalPinRequestDTO.getPinName());
        pin.setPinLocation(point);
        pin.setPinCategory(category);
        pin.setUser(user);


        return pin;
    }

    public List<PersonalPinResponseDTO> convertToRespDTOList(List<PersonalPin> pinList) {
        return pinList.stream()
                .map(pin -> new PersonalPinResponseDTO(
                        pin.getPinId(),
                        pin.getPinName(),
                        pin.getPinLocation().getCoordinate().getY(), // lat
                        pin.getPinLocation().getCoordinate().getX(), // lng
                        pin.getPinCategory().getName()
                ))
                .toList();
    }
}
