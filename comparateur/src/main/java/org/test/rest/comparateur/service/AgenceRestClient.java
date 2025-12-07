package org.test.rest.comparateur.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.test.rest.common.dto.ComparateurOfferResponse;
import org.test.rest.common.dto.HotelOfferSearchResult;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AgenceRestClient {
    
    private static final Logger logger = LoggerFactory.getLogger(AgenceRestClient.class);
    private final RestTemplate restTemplate;
    
    public AgenceRestClient() {
        this.restTemplate = new RestTemplate();
    }
    
    public List<ComparateurOfferResponse> searchOffers(String agenceUrl, String ville, String dateDebut, 
                                                      String dateFin, int nbrPersonnes, int etoileMin) {
        try {
            String url = agenceUrl + "/api/agence/recherche?ville=" + ville + 
                        "&dateDebut=" + dateDebut + "&dateFin=" + dateFin + 
                        "&etoile=" + etoileMin + "&nbrPersonnes=" + nbrPersonnes;
            
            ResponseEntity<HotelOfferSearchResult[]> response = restTemplate.exchange(
                    url, HttpMethod.GET, null, HotelOfferSearchResult[].class);
            
            HotelOfferSearchResult[] offres = response.getBody();
            if (offres == null) {
                return new ArrayList<>();
            }
            
            // Convertir les offres en format comparateur
            // Note: On a besoin des informations de l'hôtel, mais elles ne sont pas dans HotelOfferSearchResult
            // Pour simplifier, on va créer un service qui récupère aussi les infos de l'hôtel
            return List.of(); // À compléter avec les informations de l'hôtel
            
        } catch (Exception e) {
            logger.error("Erreur lors de la recherche d'offres auprès de l'agence: " + agenceUrl, e);
            return new ArrayList<>();
        }
    }
}

