package com.example.sonnenplatzerl.repositories;

import com.example.sonnenplatzerl.entities.PersonalPin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonalPinJpaRepository extends JpaRepository<PersonalPin, Integer> {
}
