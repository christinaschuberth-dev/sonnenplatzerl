package com.example.sonnenplatzerl.mapper;

import com.example.sonnenplatzerl.dtos.requestDTO.PersonalPinRequestDTO;
import com.example.sonnenplatzerl.entities.PersonalPin;
import com.example.sonnenplatzerl.entities.User;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Component;

@Component
public class PersonalPinMap {

    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    public PersonalPin convertToPersonalPin (PersonalPinRequestDTO personalPinRequestDTO, User user) {
        PersonalPin pin = new PersonalPin();

            Point point = geometryFactory.createPoint(new Coordinate(personalPinRequestDTO.getLng(), personalPinRequestDTO.getLat()));

            pin.setPinName(personalPinRequestDTO.getPinName());
            pin.setPinLocation(point);
            pin.setPinCategory(personalPinRequestDTO.getPinCategory());
            pin.setUser(user);


        return pin;
    }
}
