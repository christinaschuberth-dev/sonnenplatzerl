package com.example.sonnenplatzerl.repositories;

import com.example.sonnenplatzerl.entities.Locale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LocaleJpaRepository extends JpaRepository<Locale, Integer> {
    Optional<Locale> findByOsmId(String osmId);
}
