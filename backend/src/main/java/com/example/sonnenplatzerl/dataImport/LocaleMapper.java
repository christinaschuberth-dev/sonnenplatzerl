/*
Zuständig für Umwandeln der ehaltenen Daten in GeoJson, Speichern in  DTOs,
Umwandeln in Entities und Zurückgeben der Entities an LocaleImportService.
*/

package com.example.sonnenplatzerl.dataImport;
import com.example.sonnenplatzerl.dtos.LocaleImportDTO;
import com.example.sonnenplatzerl.entities.Category;
import com.example.sonnenplatzerl.entities.Locale;
import com.example.sonnenplatzerl.repositories.CategoryJpaRepository;
import com.example.sonnenplatzerl.repositories.LocaleJpaRepository;
import tools.jackson.databind.JsonNode;
import org.locationtech.jts.geom.*;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class LocaleMapper {

    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    private final CategoryJpaRepository categoryJpaRepository;
    private final LocaleJpaRepository localeJpaRepository;

    public LocaleMapper(CategoryJpaRepository categoryJpaRepository, LocaleJpaRepository localeJpaRepository) {
        this.categoryJpaRepository = categoryJpaRepository;
        this.localeJpaRepository = localeJpaRepository;
    }

    //Hilfsmethode zum Vermeiden von NullPointerException
    private String getTextOrNull(JsonNode properties, String key) {
        JsonNode node = properties.get(key);
        return (node != null && !node.isNull()) ? node.asString() : null;
    }

    public LocaleImportDTO mapNodeToDTO(JsonNode feature) {
        LocaleImportDTO localeImportDTO = new LocaleImportDTO();
        JsonNode properties = feature.get("tags");

        switch (feature.get("type").asString()) {

            case "node":    //für einfache Koordinaten (Punkte)
                double lat = feature.get("lat").asDouble();
                double lng = feature.get("lon").asDouble();
                Point point = geometryFactory.createPoint(new Coordinate(lng, lat));
                localeImportDTO.setLocation(point);
                break;

            case "way":     //für Polygone
                System.out.println("Way gefunden: " + feature.get("tags").get("name"));
                JsonNode wayGeometry = feature.get("geometry");
                int size = wayGeometry.size();
                if (size < 3) break;
                //Prüfen, ob die erste und letzte Coordinate gleich ist:
                Coordinate first = new Coordinate(
                        wayGeometry.get(0).get("lon").asDouble(),
                        wayGeometry.get(0).get("lat").asDouble()
                );
                Coordinate last = new Coordinate(
                        wayGeometry.get(size - 1).get("lon").asDouble(),
                        wayGeometry.get(size - 1).get("lat").asDouble()
                );

                // nur als Polygon speichern, wenn der Ring geschlossen ist (also erste und letzte Coordinate gleich ist)
                if (!first.equals(last)) {
                    // nicht geschlossen → nur als Punkt speichern
                    localeImportDTO.setLocation(geometryFactory.createPoint(first));
                    break;
                }

                Coordinate[] wayCoordinates = new Coordinate[size];
                for (int i = 0; i < size; i++) {
                    wayCoordinates[i] = new Coordinate(
                            wayGeometry.get(i).get("lon").asDouble(),
                            wayGeometry.get(i).get("lat").asDouble()
                    );
                }
                Geometry wayPolygon = geometryFactory.createPolygon(wayCoordinates);
                System.out.println("Outline wird gesetzt: " + wayPolygon);
                localeImportDTO.setOutline(wayPolygon);
                localeImportDTO.setLocation(wayPolygon.getCentroid());
                break;

            case "relation":    //für Multipolygone(vereinfacht-Löcher nicht berücksichtigt)
                System.out.println("Relation gefunden: " + feature.get("tags").get("name"));
                JsonNode members = feature.get("members");
                List<Polygon> relationPolygons = new ArrayList<>();
                for (JsonNode member : members) {
                    if (member.get("geometry") != null) {
                        JsonNode memberGeometry = member.get("geometry");
                        int memberSize = memberGeometry.size();
                        if (memberSize < 3) continue;

                        Coordinate memberFirst = new Coordinate(
                                memberGeometry.get(0).get("lon").asDouble(),
                                memberGeometry.get(0).get("lat").asDouble()
                        );
                        Coordinate memberLast = new Coordinate(
                                memberGeometry.get(memberSize - 1).get("lon").asDouble(),
                                memberGeometry.get(memberSize - 1).get("lat").asDouble()
                        );

                        Coordinate[] memberCoordinates;
                        if (!memberFirst.equals(memberLast)) {
                            memberCoordinates = new Coordinate[memberSize + 1];
                            for (int i = 0; i < memberSize; i++) {
                                memberCoordinates[i] = new Coordinate(
                                        memberGeometry.get(i).get("lon").asDouble(),
                                        memberGeometry.get(i).get("lat").asDouble()
                                );
                            }
                            memberCoordinates[memberSize] = memberCoordinates[0];
                        } else {
                            memberCoordinates = new Coordinate[memberSize];
                            for (int i = 0; i < memberSize; i++) {
                                memberCoordinates[i] = new Coordinate(
                                        memberGeometry.get(i).get("lon").asDouble(),
                                        memberGeometry.get(i).get("lat").asDouble()
                                );
                            }
                        }
                        relationPolygons.add(geometryFactory.createPolygon(memberCoordinates));
                    }
                }
                if (!relationPolygons.isEmpty()) {
                    Geometry relationGeometry = geometryFactory.createMultiPolygon(
                            relationPolygons.toArray(new Polygon[0])
                    );
                    localeImportDTO.setOutline(relationGeometry);
                    localeImportDTO.setLocation(relationGeometry.getCentroid());
                }
                break;
        }

        //restliche Felder im DTO setzen
        localeImportDTO.setOsmId(feature.get("type").asString() + "/" + feature.get("id").asString());  //type + id weil sie nur in Kombination einzigartig sind
        localeImportDTO.setName(feature.get("tags").get("name").asString());
        localeImportDTO.setCity(getTextOrNull(properties, "addr:city"));
        localeImportDTO.setCountry(getTextOrNull(properties, "addr:country"));
        localeImportDTO.setPostcode(getTextOrNull(properties, "addr:postcode"));
        localeImportDTO.setStreetname(getTextOrNull(properties, "addr:street") + " " + (getTextOrNull(properties, "addr:housenumber")));
        localeImportDTO.setCuisine(getTextOrNull(properties, "cuisine"));

        if(feature.get("tags").get("wheelchair") != null) {
            if(feature.get("tags").get("wheelchair").asString().equalsIgnoreCase("yes")){
                localeImportDTO.setWheelchair(true);
            } else if(feature.get("tags").get("wheelchair").asString().equalsIgnoreCase("no")) {
                localeImportDTO.setWheelchair(false);
            }
        }

        if(feature.get("tags").get("outdoor_seating") != null) {
            if (feature.get("tags").get("outdoor_seating").asString().equalsIgnoreCase("yes")) {
                localeImportDTO.setOutdoorSeating(true);
            } else if (feature.get("tags").get("outdoor_seating").asString().equalsIgnoreCase("no")) {
                localeImportDTO.setOutdoorSeating(false);
            }
        }

        localeImportDTO.setWebsiteLink(getTextOrNull(properties, "website"));
        localeImportDTO.setEmail(getTextOrNull(properties, "email"));
        localeImportDTO.setCategoryName(getTextOrNull(properties, "amenity"));

        return localeImportDTO;

    }

    public Locale toEntity(LocaleImportDTO localeImportDTO) {

        //Prüfen, ob Lokal schon in der DB ist
        String osmId = localeImportDTO.getOsmId();
        Optional<Locale> existingLocale = localeJpaRepository.findByOsmId(osmId);

        Locale locale;
        if (existingLocale.isPresent()) {
            locale = existingLocale.get();
        } else {
            locale = new Locale();
            locale.setOsmId(osmId);
        }

        Optional<Category> existingCategory = categoryJpaRepository.findByName(localeImportDTO.getCategoryName());
        Category category;
        if (existingCategory.isPresent()) {
            category = existingCategory.get();
        } else {
            Category newCategory = new Category();
            newCategory.setName(localeImportDTO.getCategoryName());
            category = categoryJpaRepository.save(newCategory);
        }
        
        locale.setLocation(localeImportDTO.getLocation());
        System.out.println("Outline in toEntity: " + localeImportDTO.getOutline());
        locale.setOutline(localeImportDTO.getOutline());
        locale.setName(localeImportDTO.getName());
        locale.setCity(localeImportDTO.getCity());
        locale.setCountry(localeImportDTO.getCountry());
        locale.setPostcode(localeImportDTO.getPostcode());
        locale.setStreetname(localeImportDTO.getStreetname());
        locale.setCuisine(localeImportDTO.getCuisine());
        locale.setWheelchair(localeImportDTO.isWheelchair());
        locale.setOutdoorSeating(localeImportDTO.isOutdoorSeating());
        locale.setWebsiteLink(localeImportDTO.getWebsiteLink());
        locale.setEmail(localeImportDTO.getEmail());
        locale.setCategory(category);
        return locale;
    }
}
