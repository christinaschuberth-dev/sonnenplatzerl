/*
Zuständig für Umwandeln der ehaltenen Daten in GeoJson, Speichern in  DTOs,
Umwandeln in Entities und Zurückgeben der Entities an LocaleImportService.
*/

package com.example.sonnenplatzerl.dataImport;
import com.example.sonnenplatzerl.dao.LocaleImportDAO;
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

    public LocaleImportDAO mapNodeToDTO(JsonNode feature) {
        LocaleImportDAO localeImportDAO = new LocaleImportDAO();
        JsonNode properties = feature.get("tags");

        switch (feature.get("type").asString()) {

            case "node":    //für einfache Koordinaten (Punkte)
                double lat = feature.get("lat").asDouble();
                double lng = feature.get("lon").asDouble();
                Point point = geometryFactory.createPoint(new Coordinate(lng, lat));
                localeImportDAO.setLocation(point);
                break;

            case "way":     //für Polygone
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
                    localeImportDAO.setLocation(geometryFactory.createPoint(first));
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
                localeImportDAO.setOutline(wayPolygon);
                localeImportDAO.setLocation(wayPolygon.getCentroid());
                break;

            case "relation":    //für Multipolygone(vereinfacht-Löcher nicht berücksichtigt)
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
                    localeImportDAO.setOutline(relationGeometry);
                    localeImportDAO.setLocation(relationGeometry.getCentroid());
                }
                break;
        }

        //restliche Felder im DTO setzen
        localeImportDAO.setOsmId(feature.get("type").asString() + "/" + feature.get("id").asString());  //type + id weil sie nur in Kombination einzigartig sind
        localeImportDAO.setName(feature.get("tags").get("name").asString());
        localeImportDAO.setCity(getTextOrNull(properties, "addr:city"));
        localeImportDAO.setCountry(getTextOrNull(properties, "addr:country"));
        localeImportDAO.setPostcode(getTextOrNull(properties, "addr:postcode"));

        String street = getTextOrNull(properties, "addr:street");
        String housenumber = getTextOrNull(properties, "addr:housenumber");
        if (street != null && housenumber != null) {
            localeImportDAO.setStreetname(street + " " + housenumber);
        } else if (street != null) {
            localeImportDAO.setStreetname(street);
        } else {
            localeImportDAO.setStreetname(null);
        }

        localeImportDAO.setCuisine(getTextOrNull(properties, "cuisine"));

        if(feature.get("tags").get("wheelchair") != null) {
            if(feature.get("tags").get("wheelchair").asString().equalsIgnoreCase("yes")){
                localeImportDAO.setWheelchair(true);
            } else if(feature.get("tags").get("wheelchair").asString().equalsIgnoreCase("no")) {
                localeImportDAO.setWheelchair(false);
            }
        }

        if(feature.get("tags").get("outdoor_seating") != null) {
            if (feature.get("tags").get("outdoor_seating").asString().equalsIgnoreCase("yes")) {
                localeImportDAO.setOutdoorSeating(true);
            } else if (feature.get("tags").get("outdoor_seating").asString().equalsIgnoreCase("no")) {
                localeImportDAO.setOutdoorSeating(false);
            }
        }

        localeImportDAO.setWebsiteLink(getTextOrNull(properties, "website"));
        localeImportDAO.setEmail(getTextOrNull(properties, "email"));
        localeImportDAO.setCategoryName(getTextOrNull(properties, "amenity"));

        return localeImportDAO;

    }

  private String mapCategory(String osmCategory) {
    return switch (osmCategory) {
      case "fast_food", "food_court" -> "restaurant";
      case "biergarten" -> "pub";
      case "internet_cafe" -> "cafe";
      default -> osmCategory;
    };
  }

    public Locale toEntity(LocaleImportDAO localeImportDAO) {

        //Prüfen, ob Lokal schon in der DB ist
        String osmId = localeImportDAO.getOsmId();
        Optional<Locale> existingLocale = localeJpaRepository.findByOsmId(osmId);

        Locale locale;
        if (existingLocale.isPresent()) {
            locale = existingLocale.get();
        } else {
            locale = new Locale();
            locale.setOsmId(osmId);
        }

        List<String> allowedCategories = List.of(
                "restaurant", "cafe", "bar", "pub", "food_court", "fast_food",
                "public_building", "biergarten", "internet_cafe"
        );
        if (!allowedCategories.contains(localeImportDAO.getCategoryName())){
          return null;
        }

        String mappedCategoryName = mapCategory(localeImportDAO.getCategoryName());

        Optional<Category> existingCategory = categoryJpaRepository.findByName(mappedCategoryName);

        Category category;

        if (existingCategory.isPresent()) {
            category = existingCategory.get();
        } else {
            Category newCategory = new Category();
            newCategory.setName(mappedCategoryName);
            category = categoryJpaRepository.save(newCategory);
        }
        
        locale.setLocation(localeImportDAO.getLocation());
        locale.setOutline(localeImportDAO.getOutline());
        locale.setName(localeImportDAO.getName());
        locale.setCity(localeImportDAO.getCity());
        locale.setCountry(localeImportDAO.getCountry());
        locale.setPostcode(localeImportDAO.getPostcode());
        locale.setStreetname(localeImportDAO.getStreetname());
        locale.setCuisine(localeImportDAO.getCuisine());
        locale.setWheelchair(localeImportDAO.isWheelchair());
        locale.setOutdoorSeating(localeImportDAO.isOutdoorSeating());
        locale.setWebsiteLink(localeImportDAO.getWebsiteLink());
        locale.setEmail(localeImportDAO.getEmail());
        locale.setCategory(category);

        locale.setOutline(null); // Community Feature: Outline is drawn manually!
        return locale;
    }
}
