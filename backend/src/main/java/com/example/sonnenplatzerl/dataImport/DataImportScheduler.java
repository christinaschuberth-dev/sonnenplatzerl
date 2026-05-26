/*
Zuständig für regelmäßiges Importieren der Lokaldaten von OverpassAPI und
weiterleiten an localeImportService.
*/
package com.example.sonnenplatzerl.dataImport;
import tools.jackson.databind.JsonNode;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class DataImportScheduler {

    private final OverpassService overpassService;
    private final LocaleImportService localeImportService;

    public DataImportScheduler(OverpassService overpassService, LocaleImportService localeImportService) {
        this.overpassService = overpassService;
        this.localeImportService = localeImportService;
    }

    @Scheduled(cron = "0 0 4 L * ?") //(cron = "0 0 4 L * ?")
            //(fixedRate = 300000)  //zum testen alle 5 Minuten
    public void importData() {
        int counter = 0;
        boolean successful = false;
        do {
            counter++;
            try{
                JsonNode response = overpassService.fetchLocales();
                if(response != null){
                    successful = true;
                    localeImportService.processAndSaveLocales(response);

                }
            }catch (Exception e) {
                System.out.println("Versuch " + counter + " fehlgeschlagen: " + e.getMessage());
            }
        } while (!successful && counter<3);
    }
}
