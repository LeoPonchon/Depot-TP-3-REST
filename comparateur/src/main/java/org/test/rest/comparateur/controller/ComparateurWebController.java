package org.test.rest.comparateur.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.test.rest.common.dto.ComparateurOfferResponse;
import org.test.rest.common.dto.ComparateurSearchRequest;

import java.util.Arrays;
import java.util.Collections;

@Controller
public class ComparateurWebController {
    
    private static final Logger logger = LoggerFactory.getLogger(ComparateurWebController.class);
    private final RestTemplate restTemplate;
    
    @Autowired
    public ComparateurWebController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    @GetMapping("/")
    public String index(Model model) {
        // Initialiser offres à null pour afficher le formulaire
        model.addAttribute("offres", null);
        return "index";
    }
    
    @PostMapping("/recherche")
    public String rechercher(@RequestParam String ville,
                            @RequestParam String dateDebut,
                            @RequestParam String dateFin,
                            @RequestParam int nbrPersonnes,
                            @RequestParam int etoileMin,
                            Model model) {
        try {
            ComparateurSearchRequest request = new ComparateurSearchRequest(
                    ville, dateDebut, dateFin, nbrPersonnes, etoileMin);
            
            // Appeler l'API REST du comparateur
            ComparateurOfferResponse[] offres = restTemplate.postForObject(
                    "http://localhost:8090/api/comparateur/recherche", 
                    request, ComparateurOfferResponse[].class);
            
            model.addAttribute("offres", offres != null ? Arrays.asList(offres) : Collections.emptyList());
            return "index"; // Utiliser le même template avec les résultats
        } catch (Exception e) {
            logger.error("Erreur lors de la recherche", e);
            model.addAttribute("errorMessage", "Erreur lors de la recherche : " + e.getMessage());
            model.addAttribute("offres", null);
            return "index";
        }
    }
    
    @GetMapping("/reserver")
    public String reserver(@RequestParam(required = false) String agence,
                          @RequestParam(required = false) String hotel,
                          @RequestParam(required = false) String prix,
                          Model model) {
        model.addAttribute("agence", agence);
        model.addAttribute("hotel", hotel);
        model.addAttribute("prix", prix);
        return "reserver";
    }
}

