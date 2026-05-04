/*
Zuständig für OverpassAPI Abfrage.
 */
package com.example.sonnenplatzerl.dataImport;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class OverpassService {

    private final RestClient restClient = RestClient.create();

    public JsonNode fetchLocales() {
        String query = """
                    [out:json][timeout:60];
                    area["name"="Wien"]["boundary"="administrative"]->.searchArea;
                    nwr["amenity"~"restaurant|cafe|bar|pub|biergarten|food_court|fast_food"](area.searchArea);
                    out geom;
                    """;

        return restClient.post()
                .uri("https://overpass-api.de/api/interpreter")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)                 //API erwartet Formular Parameter (data=...)
                .body("data=" + URLEncoder.encode(query, StandardCharsets.UTF_8))
                .retrieve()
                .body(JsonNode.class);
    }

}
