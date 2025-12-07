package org.test.rest.comparateur.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.test.rest.common.dto.AgenceOfferResponse;
import org.test.rest.common.dto.ComparateurOfferResponse;
import org.test.rest.common.dto.ComparateurSearchRequest;
import org.test.rest.common.dto.ErrorResponse;
import org.test.rest.common.dto.HotelOfferSearchResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comparateur")
public class ComparateurRestController {
    
    private static final Logger logger = LoggerFactory.getLogger(ComparateurRestController.class);
    
    @Value("${comparateur.agences}")
    private String agencesUrls;
    
    private final RestTemplate restTemplate;
    
    @Autowired
    public ComparateurRestController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    /**
     * Service REST pour comparer les offres des agences
     * POST /api/comparateur/recherche
     */
    @PostMapping("/recherche")
    public ResponseEntity<?> comparerOffres(@RequestBody ComparateurSearchRequest request) {
        try {
            List<ComparateurOfferResponse> toutesLesOffres = new ArrayList<>();
            
            // Liste des URLs des agences (configurée dans application.properties)
            String[] agences = agencesUrls.split(",");
            
            for (String agenceUrl : agences) {
                agenceUrl = agenceUrl.trim();
                try {
                    String url = agenceUrl + "/api/agence/recherche?ville=" + request.getVille() + 
                                "&dateDebut=" + request.getDateDebut() + "&dateFin=" + request.getDateFin() + 
                                "&etoile=" + request.getEtoileMin() + "&nbrPersonnes=" + request.getNbrPersonnes();
                    
                    ResponseEntity<AgenceOfferResponse[]> response = restTemplate.getForEntity(
                            url, AgenceOfferResponse[].class);
                    
                    AgenceOfferResponse[] offresEnrichies = response.getBody();
                    if (offresEnrichies != null) {
                        // Extraire le nom de l'agence depuis l'URL
                        String nomAgence = extractAgenceName(agenceUrl);
                        
                        // Convertir les offres enrichies en format comparateur
                        for (AgenceOfferResponse offreEnrichie : offresEnrichies) {
                            HotelOfferSearchResult offre = offreEnrichie.getOffre();
                            ComparateurOfferResponse comparateurOffre = new ComparateurOfferResponse(
                                    offreEnrichie.getNomHotel() != null ? offreEnrichie.getNomHotel() : "Hôtel",
                                    offreEnrichie.getAdresse() != null ? offreEnrichie.getAdresse() : "",
                                    offreEnrichie.getPays() != null ? offreEnrichie.getPays() : "France",
                                    offreEnrichie.getVille() != null ? offreEnrichie.getVille() : request.getVille(),
                                    offreEnrichie.getCoordonneesGps() != null ? offreEnrichie.getCoordonneesGps() : "0,0",
                                    offreEnrichie.getEtoile() != null ? offreEnrichie.getEtoile() : request.getEtoileMin(),
                                    offre.getNombreLitsProposes(),
                                    offre.getPrixFinal(),
                                    nomAgence,
                                    offre.getImageUrl()
                            );
                            toutesLesOffres.add(comparateurOffre);
                        }
                    }
                } catch (Exception e) {
                    logger.warn("Erreur lors de la récupération des offres de l'agence: " + agenceUrl, e);
                }
            }
            
            return ResponseEntity.ok(toutesLesOffres);
            
        } catch (Exception e) {
            logger.error("Erreur lors de la comparaison des offres", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("INTERNAL_ERROR", "Erreur serveur", 500));
        }
    }
    
    private String extractAgenceName(String url) {
        // Extraire le nom de l'agence depuis l'URL ou utiliser un mapping
        if (url.contains("8080")) return "Voyages Etoiles";
        if (url.contains("8081")) return "Horizon Bleu";
        if (url.contains("8082")) return "Destinations Privilège";
        return "Agence Inconnue";
    }
}

