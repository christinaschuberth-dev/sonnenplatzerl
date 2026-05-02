package com.example.sonnenplatzerl.dataImport;

import com.example.sonnenplatzerl.dto.LocaleImportDTO;
import com.example.sonnenplatzerl.entities.Locale;
import com.example.sonnenplatzerl.repositories.LocaleJpaRepository;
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

            if (properties == null || properties.get("name") == null || !hasGeometry) {
                skipped++;
                continue;
            }
            //dann in DTO umwandeln, in Entity umwandeln und speichern
            LocaleImportDTO localeImportDTO = localeMapper.mapNodeToDTO(feature);
            Locale locale = localeMapper.toEntity(localeImportDTO);
            localeJpaRepository.save(locale);
            saved++;
        }
        System.out.println("Total: " + total + ", Skipped: " + skipped + ", Saved: " + saved);
    }
}
