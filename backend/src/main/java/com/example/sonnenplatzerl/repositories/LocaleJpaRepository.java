package com.example.sonnenplatzerl.repositories;

import com.example.sonnenplatzerl.entities.Locale;
import org.locationtech.jts.geom.Point;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocaleJpaRepository extends JpaRepository<Locale, Integer> {
    Optional<Locale> findByOsmId(String osmId);



//  @Query(value = " SELECT *FROM locale l WHERE l.location ST_MakeEnvelope(:swLng,:swLat,:neLng,:neLat, 4326) AND ST_Within( l.location, ST_MakeEnvelope(:swLng,:swLat,:neLng,:neLat, 4326))", nativeQuery = true)
//  List<Locale> findWithinBounds(
//          @Param("swLng") double swLng,
//          @Param("swLat") double swLat,
//          @Param("neLng") double neLng,
//          @Param("neLat") double neLat
//  );


  @Query(value = "SELECT * FROM locale l WHERE ST_Within(l.location, ST_MakeEnvelope(:swLng, :swLat, :neLng, :neLat, 4326))", nativeQuery = true)
  List<Locale> findWithinBounds(
          @Param("swLng") double swLng,
          @Param("swLat") double swLat,
          @Param("neLng") double neLng,
          @Param("neLat") double neLat
  );
}
