package org.test.rest.agence.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.test.rest.common.dto.HotelDetailsResponse;
import org.test.rest.common.dto.HotelOfferSearchResult;
import org.test.rest.common.dto.ReservationRequest;
import org.test.rest.common.dto.ReservationResponse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class HotelRestClient {
    
    private static final Logger logger = LoggerFactory.getLogger(HotelRestClient.class);
    private final RestTemplate restTemplate;
    
    public HotelRestClient() {
        this.restTemplate = new RestTemplate();
    }
    
    public HotelDetailsResponse getHotelInfo(String hotelUrl, String nomAgence, String motDePasse) {
        try {
            String url = hotelUrl + "/api/hotel/info?nomAgence=" + nomAgence + "&motDePasse=" + motDePasse;
            ResponseEntity<HotelDetailsResponse> response = restTemplate.getForEntity(url, HotelDetailsResponse.class);
            return response.getBody();
        } catch (org.springframework.web.client.ResourceAccessException e) {
            // Connexion refusée - l'hôtel n'est probablement pas encore démarré
            logger.debug("Hôtel non disponible (pas encore démarré?): {}", hotelUrl);
            return null;
        } catch (Exception e) {
            logger.warn("Erreur lors de la récupération des informations de l'hôtel: {} - {}", hotelUrl, e.getMessage());
            return null;
        }
    }
    
    public List<HotelOfferSearchResult> searchAvailableRooms(String hotelUrl, String dateDebut, 
                                                             String dateFin, int nbrPersonnes, String token) {
        try {
            HttpHeaders headers = new HttpHeaders();
            if (token != null) {
                headers.set("X-Agency-Token", token);
            }
            HttpEntity<?> entity = new HttpEntity<>(headers);
            
            String url = hotelUrl + "/api/hotel/disponibilites?dateDebut=" + dateDebut + 
                        "&dateFin=" + dateFin + "&nbrPersonnes=" + nbrPersonnes;
            
            ResponseEntity<HotelOfferSearchResult[]> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity, HotelOfferSearchResult[].class);
            
            return Arrays.asList(response.getBody());
        } catch (org.springframework.web.client.ResourceAccessException e) {
            // Connexion refusée - l'hôtel n'est probablement pas disponible
            logger.debug("Hôtel non disponible: {}", hotelUrl);
            return Collections.emptyList();
        } catch (Exception e) {
            logger.warn("Erreur lors de la recherche de chambres disponibles: {} - {}", hotelUrl, e.getMessage());
            return Collections.emptyList();
        }
    }
    
    public ReservationResponse makeReservation(String hotelUrl, ReservationRequest request) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            HttpEntity<ReservationRequest> entity = new HttpEntity<>(request, headers);
            
            String url = hotelUrl + "/api/hotel/reservations";
            ResponseEntity<ReservationResponse> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, ReservationResponse.class);
            
            return response.getBody();
        } catch (org.springframework.web.client.ResourceAccessException e) {
            logger.warn("Hôtel non disponible pour la réservation: {}", hotelUrl);
            return new ReservationResponse(null, "Hôtel non disponible", false);
        } catch (Exception e) {
            logger.warn("Erreur lors de la réservation: {} - {}", hotelUrl, e.getMessage());
            return new ReservationResponse(null, "Erreur lors de la réservation", false);
        }
    }
}

