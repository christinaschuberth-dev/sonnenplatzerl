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




  @Query(value = "SELECT * FROM locale l WHERE ST_Within(l.location, ST_MakeEnvelope(:swLng, :swLat, :neLng, :neLat, 4326)) ORDER BY l.outdoor_seating DESC LIMIT :limit", nativeQuery = true)
  List<Locale> findWithinBounds(
          @Param("swLng") double swLng,
          @Param("swLat") double swLat,
          @Param("neLng") double neLng,
          @Param("neLat") double neLat,
          @Param("limit") int limit
  );

  @Query(value = "SELECT l.* FROM locale l " +
          "JOIN category c ON l.category_id = c.category_id " +
          "WHERE ST_Within(l.location, ST_MakeEnvelope(:swLng, :swLat, :neLng, :neLat, 4326)) " +
          "AND LOWER(c.name) = LOWER(:category) " +
          "ORDER BY l.outdoor_seating DESC LIMIT 50", nativeQuery = true)
  List<Locale> findWithinBoundsByCategory(
          @Param("swLng") double swLng,
          @Param("swLat") double swLat,
          @Param("neLng") double neLng,
          @Param("neLat") double neLat,
          @Param("category") String category
  );

  @Query(value = """
  SELECT *, similarity(name, :name) AS sim
  FROM locale
  WHERE similarity(name, :name) > 0.1
  ORDER BY sim DESC
  LIMIT 10
  """, nativeQuery = true)
  List<Locale> findByPartialName(@Param("name") String name);


  // All locales without outline column

  //Only id + outline column -> gives also back NULL to filter in frontend
  @Query(value = """
  SELECT l.locale_id, l.outline, l.center_lat, l.center_lng
  FROM locale l
  WHERE l.locale_id IN (:idList)
  """, nativeQuery = true)
  List<LocaleOutline> findOutlinesByIds(@Param("idList") List<Integer> idList);


}
