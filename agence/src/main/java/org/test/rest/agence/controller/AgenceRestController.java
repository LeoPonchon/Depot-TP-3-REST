package org.test.rest.agence.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.test.rest.agence.model.Client;
import org.test.rest.agence.model.HotelPartenaire;
import org.test.rest.agence.model.ReservationClient;
import org.test.rest.agence.repository.ClientRepository;
import org.test.rest.agence.repository.HotelPartenaireRepository;
import org.test.rest.agence.repository.ReservationClientRepository;
import org.test.rest.agence.service.Agence;
import org.test.rest.agence.service.HotelRestClient;
import org.test.rest.common.dto.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/agence")
public class AgenceRestController {
    
    private static final Logger logger = LoggerFactory.getLogger(AgenceRestController.class);
    
    private final HotelPartenaireRepository hotelPartenaireRepository;
    private final ClientRepository clientRepository;
    private final ReservationClientRepository reservationClientRepository;
    private final HotelRestClient hotelRestClient;
    private final Agence agence;
    
    @Autowired
    public AgenceRestController(HotelPartenaireRepository hotelPartenaireRepository,
                               ClientRepository clientRepository,
                               ReservationClientRepository reservationClientRepository,
                               HotelRestClient hotelRestClient,
                               Agence agence) {
        this.hotelPartenaireRepository = hotelPartenaireRepository;
        this.clientRepository = clientRepository;
        this.reservationClientRepository = reservationClientRepository;
        this.hotelRestClient = hotelRestClient;
        this.agence = agence;
    }
    
    /**
     * Recherche d'offres auprès de tous les hôtels partenaires
     * GET /api/agence/recherche?ville=...&dateDebut=...&dateFin=...&prixMin=...&prixMax=...&etoile=...&nbrPersonnes=...
     */
    @GetMapping("/recherche")
    public ResponseEntity<?> rechercherOffres(
            @RequestParam(required = false) String ville,
            @RequestParam String dateDebut,
            @RequestParam String dateFin,
            @RequestParam(required = false) Float prixMin,
            @RequestParam(required = false) Float prixMax,
            @RequestParam(required = false) Integer etoile,
            @RequestParam int nbrPersonnes) {
        
        try {
            List<HotelPartenaire> hotels = ville != null 
                    ? hotelPartenaireRepository.findByVille(ville)
                    : hotelPartenaireRepository.findAll();
            
            List<org.test.rest.common.dto.AgenceOfferResponse> toutesLesOffres = new ArrayList<>();
            
            for (HotelPartenaire hotel : hotels) {
                // Synchroniser les métadonnées si elles ne sont pas encore disponibles
                if (hotel.getNom() == null || hotel.getToken() == null) {
                    try {
                        org.test.rest.common.dto.HotelDetailsResponse info = hotelRestClient.getHotelInfo(
                                hotel.getUrl(), agence.getLogin(), agence.getMotDePasse());
                        if (info != null) {
                            hotel.setNom(info.getNom());
                            hotel.setMarque(info.getMarque());
                            hotel.setPays(info.getPays());
                            hotel.setVille(info.getVille());
                            hotel.setAdresse(info.getAdresse());
                            hotel.setCoordonneesGps(info.getCoordonneesGps());
                            hotel.setEtoile(info.getEtoile());
                            hotel.setToken(info.getToken());
                            hotelPartenaireRepository.save(hotel);
                        }
                    } catch (Exception e) {
                        logger.debug("Impossible de synchroniser les métadonnées de l'hôtel: {}", hotel.getUrl());
                    }
                }
                
                // Filtrer par étoiles si demandé
                if (etoile != null && hotel.getEtoile() != null && hotel.getEtoile() < etoile) {
                    continue;
                }
                
                // Récupérer le token de l'agence pour cet hôtel
                String token = hotel.getToken();
                
                List<HotelOfferSearchResult> offres = hotelRestClient.searchAvailableRooms(
                        hotel.getUrl(), dateDebut, dateFin, nbrPersonnes, token);
                
                // Filtrer par prix si demandé
                if (prixMin != null || prixMax != null) {
                    offres = offres.stream()
                            .filter(offre -> {
                                if (prixMin != null && offre.getPrixFinal() < prixMin) return false;
                                if (prixMax != null && offre.getPrixFinal() > prixMax) return false;
                                return true;
                            })
                            .collect(Collectors.toList());
                }
                
                // Enrichir les offres avec les informations de l'hôtel
                for (HotelOfferSearchResult offre : offres) {
                    org.test.rest.common.dto.AgenceOfferResponse offreEnrichie = 
                            new org.test.rest.common.dto.AgenceOfferResponse(
                                    offre,
                                    hotel.getNom(),
                                    hotel.getAdresse(),
                                    hotel.getPays(),
                                    hotel.getVille(),
                                    hotel.getCoordonneesGps(),
                                    hotel.getEtoile(),
                                    hotel.getMarque()
                            );
                    toutesLesOffres.add(offreEnrichie);
                }
            }
            
            return ResponseEntity.ok(toutesLesOffres);
            
        } catch (Exception e) {
            logger.error("Erreur lors de la recherche d'offres", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("INTERNAL_ERROR", "Erreur serveur", 500));
        }
    }
    
    /**
     * Effectuer une réservation
     * POST /api/agence/reservations
     */
    @PostMapping("/reservations")
    public ResponseEntity<?> effectuerReservation(@RequestBody ReservationRequest request) {
        try {
            // Trouver l'hôtel partenaire correspondant à la chambre
            // Pour simplifier, on suppose que request contient l'URL de l'hôtel ou on le trouve via la chambre
            // Ici, on va chercher dans tous les hôtels partenaires
            
            HotelPartenaire hotelPartenaire = null;
            for (HotelPartenaire hotel : hotelPartenaireRepository.findAll()) {
                List<HotelOfferSearchResult> offres = hotelRestClient.searchAvailableRooms(
                        hotel.getUrl(), request.getDateDebut(), request.getDateFin(), 
                        request.getNbrPersonnes(), hotel.getToken());
                
                boolean found = offres.stream()
                        .anyMatch(offre -> offre.getIdChambre().equals(request.getChambreId()));
                
                if (found) {
                    hotelPartenaire = hotel;
                    break;
                }
            }
            
            if (hotelPartenaire == null) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("BAD_REQUEST", "Hôtel partenaire non trouvé", 400));
            }
            
            // Mettre le token dans la requête
            request.setToken(hotelPartenaire.getToken());
            
            // Appeler le service REST de l'hôtel
            ReservationResponse response = hotelRestClient.makeReservation(
                    hotelPartenaire.getUrl(), request);
            
            if (response.isSuccess()) {
                // Créer ou récupérer le client
                Client client = clientRepository.findByNomAndPrenom(request.getNom(), request.getPrenom())
                        .orElse(Client.create(request.getNom(), request.getPrenom(), request.getNumeroTelephone()));
                
                if (client.getId() == 0) {
                    client = clientRepository.save(client);
                }
                
                // Récupérer les détails de l'offre pour obtenir le numéro de chambre et le prix
                List<HotelOfferSearchResult> offres = hotelRestClient.searchAvailableRooms(
                        hotelPartenaire.getUrl(), request.getDateDebut(), request.getDateFin(), 
                        request.getNbrPersonnes(), hotelPartenaire.getToken());
                HotelOfferSearchResult offreChoisie = offres.stream()
                        .filter(offre -> offre.getIdChambre().equals(request.getChambreId()))
                        .findFirst()
                        .orElse(null);
                
                if (offreChoisie != null) {
                    // Enregistrer la réservation côté agence avec toutes les informations
                    java.time.LocalDate dateDebutLocal = java.time.LocalDate.parse(
                            request.getDateDebut(), java.time.format.DateTimeFormatter.ISO_DATE);
                    java.time.LocalDate dateFinLocal = java.time.LocalDate.parse(
                            request.getDateFin(), java.time.format.DateTimeFormatter.ISO_DATE);
                    ReservationClient reservationClient = ReservationClient.create(
                            response.getReservationId(), hotelPartenaire, client, request.getTokenPaiement(),
                            request.getChambreId(), offreChoisie.getNumero(), dateDebutLocal, dateFinLocal,
                            request.getNbrPersonnes(), offreChoisie.getPrixFinal(), offreChoisie.getPrixBase(),
                            offreChoisie.getPourcentageReduction());
                    reservationClientRepository.save(reservationClient);
                }
            }
            
            return ResponseEntity.status(response.isSuccess() ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST)
                    .body(response);
            
        } catch (Exception e) {
            logger.error("Erreur lors de la réservation", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("INTERNAL_ERROR", "Erreur serveur", 500));
        }
    }
}

