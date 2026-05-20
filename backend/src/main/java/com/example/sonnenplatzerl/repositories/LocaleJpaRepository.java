package com.example.sonnenplatzerl.repositories;

import com.example.sonnenplatzerl.entities.Locale;
import com.example.sonnenplatzerl.interfaces.LocaleOutline;
import org.geolatte.geom.Geometry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocaleJpaRepository extends JpaRepository<Locale, Integer> {
    Optional<Locale> findByOsmId(String osmId);


//  @Query(value = "SELECT * FROM locale l WHERE ST_Within(l.location, ST_MakeEnvelope(:swLng, :swLat, :neLng, :neLat, 4326)) AND l.outline IS NULL ORDER BY l.outdoor_seating DESC LIMIT 80", nativeQuery = true )
//  List<Locale> findWithinBounds(
//          @Param("swLng") double swLng,
//          @Param("swLat") double swLat,
//          @Param("neLng") double neLng,
//          @Param("neLat") double neLat
//  );

//  @Query(value = "SELECT * FROM locale l WHERE ST_Within(l.location, ST_MakeEnvelope(:swLng, :swLat, :neLng, :neLat, 4326)) AND l.outline IS NOT NULL ORDER BY l.outdoor_seating DESC LIMIT 80", nativeQuery = true )
//  List<Locale> findWithinBounds(
//          @Param("swLng") double swLng,
//          @Param("swLat") double swLat,
//          @Param("neLng") double neLng,
//          @Param("neLat") double neLat
//  );




  @Query(value = "SELECT * FROM locale l WHERE ST_Within(l.location, ST_MakeEnvelope(:swLng, :swLat, :neLng, :neLat, 4326)) ORDER BY l.outdoor_seating DESC LIMIT 80", nativeQuery = true)
  List<Locale> findWithinBounds(
          @Param("swLng") double swLng,
          @Param("swLat") double swLat,
          @Param("neLng") double neLng,
          @Param("neLat") double neLat
  );


  // All locales without outline column

  //Only id + outline column -> gives also back NULL to filter in frontend
  @Query(value = """
  SELECT l.locale_id, l.outline
  FROM locale l
  WHERE l.locale_id IN (:idList)
  """, nativeQuery = true)
  List<LocaleOutline> findOutlinesByIds(@Param("idList") List<Integer> idList);


}
