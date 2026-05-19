/*
Zuständig für Prüfung der Gültigkeit der erhaltenen Daten, Weiterleiten an Mapper und
Speichern in der DB.
*/

package com.example.sonnenplatzerl.dataImport;
import com.example.sonnenplatzerl.dao.LocaleImportDAO;
import com.example.sonnenplatzerl.entities.Locale;
import com.example.sonnenplatzerl.repositories.LocaleJpaRepository;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

@Service
public class LocaleImportService {

    private final LocaleMapper localeMapper;
    private final LocaleJpaRepository localeJpaRepository;
    public LocaleImportService (LocaleMapper localeMapper, LocaleJpaRepository localeJpaRepository) {
        this.localeMapper = localeMapper;
        this.localeJpaRepository = localeJpaRepository;
    }

    @Transactional      //bewirkt, dass alle gespeicherten Lokale gesammelt und dann gemeinsam in DB gespeichert werden (sonst immer nur 1 Zeile gespeichert)
    public void processAndSaveLocales(JsonNode response) {
        int total = 0;
        int skipped = 0;
        int saved = 0;

        for (JsonNode feature : response.get("elements")) {
            total++;
            //erst überprüfen ob obligatorische Daten vorhanden sind
            JsonNode properties = feature.get("tags");
            JsonNode geometry = feature.get("geometry");
            String type = feature.get("type").asString();
            boolean hasGeometry = false;

            if (type.equals("node")) {
                hasGeometry = feature.get("lat") != null && feature.get("lon") != null;
            } else if (type.equals("way")) {
                hasGeometry = feature.get("geometry") != null;
            } else if (type.equals("relation")) {
                hasGeometry = feature.get("members") != null;
            }

            if (properties == null || properties.get("name") == null || !hasGeometry) { //locale category abfangen
                skipped++;
                continue;
            }
            //dann in DTO umwandeln, in Entity umwandeln und speichern
            LocaleImportDAO localeImportDAO = localeMapper.mapNodeToDTO(feature);
            Locale locale = localeMapper.toEntity(localeImportDAO);
            if(locale==null){ //if category not accepted then locale is null
              System.out.println("teast");
              continue;
            }

            localeJpaRepository.save(locale);
            saved++; //testing
            if (saved == 1) {
                System.out.println("Erstes Lokal gespeichert: " + locale.getName());
                System.out.println("Count in DB: " + localeJpaRepository.count());
            }
            if (saved <= 3) {
                System.out.println("OsmId: " + locale.getOsmId() + ", Name: " + locale.getName());
            }
        }
        System.out.println("Total: " + total + ", Skipped: " + skipped + ", Saved: " + saved);
    }
}
