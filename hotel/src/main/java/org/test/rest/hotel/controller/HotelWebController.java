package org.test.rest.hotel.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.test.rest.common.dto.HotelOfferSearchResult;
import org.test.rest.hotel.service.Hotel;

import java.util.Arrays;
import java.util.List;

@Controller
public class HotelWebController {
    
    private static final Logger logger = LoggerFactory.getLogger(HotelWebController.class);
    
    private final Hotel currentHotel;
    private final RestTemplate restTemplate;
    
    @Value("${server.port:9001}")
    private int serverPort;
    
    @Autowired
    public HotelWebController(Hotel currentHotel) {
        this.currentHotel = currentHotel;
        this.restTemplate = new RestTemplate();
    }
    
    @GetMapping("/")
    public String index(Model model) {
        String hotelName = currentHotel.getFormatedName();
        model.addAttribute("hotel", currentHotel);
        model.addAttribute("offres", null);
        model.addAttribute("primaryColor", getPrimaryColor(hotelName));
        model.addAttribute("secondaryColor", getSecondaryColor(hotelName));
        return "index";
    }
    
    @PostMapping("/recherche")
    public String rechercher(@RequestParam String dateDebut,
                            @RequestParam String dateFin,
                            @RequestParam int nbrPersonnes,
                            @RequestParam(required = false) String token,
                            Model model) {
        try {
            String url = String.format("http://localhost:%d/api/hotel/disponibilites?dateDebut=%s&dateFin=%s&nbrPersonnes=%d",
                    serverPort, dateDebut, dateFin, nbrPersonnes);
            
            HotelOfferSearchResult[] offres = restTemplate.getForObject(url, HotelOfferSearchResult[].class);
            
            String hotelName = currentHotel.getFormatedName();
            model.addAttribute("hotel", currentHotel);
            model.addAttribute("offres", offres != null ? Arrays.asList(offres) : List.of());
            model.addAttribute("primaryColor", getPrimaryColor(hotelName));
            model.addAttribute("secondaryColor", getSecondaryColor(hotelName));
            model.addAttribute("dateDebut", dateDebut);
            model.addAttribute("dateFin", dateFin);
            model.addAttribute("nbrPersonnes", nbrPersonnes);
            return "index";
        } catch (Exception e) {
            logger.error("Erreur lors de la recherche", e);
            String hotelName = currentHotel.getFormatedName();
            model.addAttribute("hotel", currentHotel);
            model.addAttribute("errorMessage", "Erreur lors de la recherche : " + e.getMessage());
            model.addAttribute("offres", null);
            model.addAttribute("primaryColor", getPrimaryColor(hotelName));
            model.addAttribute("secondaryColor", getSecondaryColor(hotelName));
            return "index";
        }
    }
    
    @GetMapping("/reserver")
    public String reserver(@RequestParam String chambreId,
                          @RequestParam String dateDebut,
                          @RequestParam String dateFin,
                          @RequestParam int nbrPersonnes,
                          @RequestParam float prix,
                          Model model) {
        String hotelName = currentHotel.getFormatedName();
        model.addAttribute("hotel", currentHotel);
        model.addAttribute("chambreId", chambreId);
        model.addAttribute("dateDebut", dateDebut);
        model.addAttribute("dateFin", dateFin);
        model.addAttribute("nbrPersonnes", nbrPersonnes);
        model.addAttribute("prix", prix);
        model.addAttribute("primaryColor", getPrimaryColor(hotelName));
        model.addAttribute("secondaryColor", getSecondaryColor(hotelName));
        return "reserver";
    }
    
    @PostMapping("/reserver/confirmer")
    public String confirmerReservation(@RequestParam String chambreId,
                                       @RequestParam String dateDebut,
                                       @RequestParam String dateFin,
                                       @RequestParam int nbrPersonnes,
                                       @RequestParam String nom,
                                       @RequestParam String prenom,
                                       @RequestParam String numeroTelephone,
                                       @RequestParam String tokenPaiement,
                                       @RequestParam(required = false) String token,
                                       Model model) {
        try {
            // Appeler l'API REST pour effectuer la réservation
            String url = String.format("http://localhost:%d/api/hotel/reservations", serverPort);
            
            org.test.rest.common.dto.ReservationRequest request = new org.test.rest.common.dto.ReservationRequest();
            request.setChambreId(chambreId);
            request.setDateDebut(dateDebut);
            request.setDateFin(dateFin);
            request.setNbrPersonnes(nbrPersonnes);
            request.setNom(nom);
            request.setPrenom(prenom);
            request.setNumeroTelephone(numeroTelephone);
            request.setTokenPaiement(tokenPaiement);
            request.setToken(token);
            
            org.test.rest.common.dto.ReservationResponse response = restTemplate.postForObject(
                    url, request, org.test.rest.common.dto.ReservationResponse.class);
            
            String hotelName = currentHotel.getFormatedName();
            if (response != null && response.isSuccess()) {
                model.addAttribute("hotel", currentHotel);
                model.addAttribute("reservationId", response.getReservationId());
                model.addAttribute("primaryColor", getPrimaryColor(hotelName));
                model.addAttribute("secondaryColor", getSecondaryColor(hotelName));
                return "confirmation";
            } else {
                model.addAttribute("hotel", currentHotel);
                model.addAttribute("errorMessage", response != null ? response.getMessage() : "Erreur lors de la réservation");
                model.addAttribute("primaryColor", getPrimaryColor(hotelName));
                model.addAttribute("secondaryColor", getSecondaryColor(hotelName));
                return "reserver";
            }
        } catch (Exception e) {
            logger.error("Erreur lors de la confirmation", e);
            String hotelName = currentHotel.getFormatedName();
            model.addAttribute("hotel", currentHotel);
            model.addAttribute("errorMessage", "Erreur lors de la réservation : " + e.getMessage());
            model.addAttribute("primaryColor", getPrimaryColor(hotelName));
            model.addAttribute("secondaryColor", getSecondaryColor(hotelName));
            return "reserver";
        }
    }
    
    private String getPrimaryColor(String hotelName) {
        // Couleurs différentes pour chaque hôtel
        if (hotelName.contains("novotel")) return "blue";
        if (hotelName.contains("maison_albar")) return "purple";
        if (hotelName.contains("ducs")) return "indigo";
        if (hotelName.contains("mercure")) return "red";
        if (hotelName.contains("citadines")) return "green";
        if (hotelName.contains("consuls")) return "teal";
        return "blue";
    }
    
    private String getSecondaryColor(String hotelName) {
        // Couleurs secondaires pour chaque hôtel
        if (hotelName.contains("novotel")) return "600";
        if (hotelName.contains("maison_albar")) return "600";
        if (hotelName.contains("ducs")) return "600";
        if (hotelName.contains("mercure")) return "600";
        if (hotelName.contains("citadines")) return "600";
        if (hotelName.contains("consuls")) return "600";
        return "600";
    }
    
    private String getHoverColor(String hotelName) {
        // Couleurs au survol pour chaque hôtel
        if (hotelName.contains("novotel")) return "700";
        if (hotelName.contains("maison_albar")) return "700";
        if (hotelName.contains("ducs")) return "700";
        if (hotelName.contains("mercure")) return "700";
        if (hotelName.contains("citadines")) return "700";
        if (hotelName.contains("consuls")) return "700";
        return "700";
    }
}

