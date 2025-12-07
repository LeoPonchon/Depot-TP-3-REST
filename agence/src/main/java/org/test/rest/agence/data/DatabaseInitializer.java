package org.test.rest.agence.data;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.test.rest.agence.model.HotelPartenaire;
import org.test.rest.agence.repository.HotelPartenaireRepository;
import org.test.rest.agence.service.Agence;
import org.test.rest.agence.service.HotelRestClient;
import org.test.rest.common.dto.HotelDetailsResponse;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class DatabaseInitializer {
    
    private static final Map<String, List<String>> DEFAULT_PARTNERS;
    
    static {
        Map<String, List<String>> partners = new HashMap<>();
        partners.put("Voyages Etoiles", Arrays.asList(
                "http://localhost:9001",
                "http://localhost:9002",
                "http://localhost:9004",
                "http://localhost:9005"));
        partners.put("Horizon Bleu", Arrays.asList(
                "http://localhost:9001",
                "http://localhost:9003",
                "http://localhost:9004"));
        partners.put("Destinations Privilège", Arrays.asList(
                "http://localhost:9001",
                "http://localhost:9003",
                "http://localhost:9006"));
        DEFAULT_PARTNERS = Collections.unmodifiableMap(partners);
    }

    private final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);

    @Bean
    CommandLineRunner initDataBase(HotelPartenaireRepository hotelRepo, 
                                  HotelRestClient hotelRestClient, 
                                  Agence currentAgence) {
        return args -> {
            logger.info("Initialisation des hôtels partenaires pour l'agence '{}'", currentAgence.getNom());
            DEFAULT_PARTNERS.getOrDefault(currentAgence.getNom(), Collections.emptyList())
                    .forEach(url -> {
                        if (hotelRepo.findAll().stream().noneMatch(h -> h.getUrl().equals(url))) {
                            HotelPartenaire partenaire = HotelPartenaire.fromUrl(url);
                            hotelRepo.save(partenaire);
                            
                            // Récupérer les métadonnées de l'hôtel
                            try {
                                HotelDetailsResponse details = hotelRestClient.getHotelInfo(
                                        url, currentAgence.getLogin(), currentAgence.getMotDePasse());
                                if (details != null) {
                                    partenaire.setNom(details.getNom());
                                    partenaire.setMarque(details.getMarque());
                                    partenaire.setPays(details.getPays());
                                    partenaire.setVille(details.getVille());
                                    partenaire.setAdresse(details.getAdresse());
                                    partenaire.setCoordonneesGps(details.getCoordonneesGps());
                                    partenaire.setEtoile(details.getEtoile());
                                    partenaire.setToken(details.getToken());
                                    hotelRepo.save(partenaire);
                                    logger.info("Métadonnées de l'hôtel partenaire '{}' synchronisées", details.getNom());
                                }
                            } catch (Exception e) {
                                logger.debug("Hôtel non disponible au démarrage (sera synchronisé plus tard): {}", url);
                                // L'hôtel sera synchronisé automatiquement lors de la première utilisation
                            }
                        }
                    });
            logger.info("Initialisation des partenaires terminée pour l'agence '{}'", currentAgence.getNom());
        };
    }
}

