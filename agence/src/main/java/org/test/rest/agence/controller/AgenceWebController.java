package org.test.rest.agence.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.test.rest.agence.model.Client;
import org.test.rest.agence.model.HotelPartenaire;
import org.test.rest.agence.model.ReservationClient;
import org.test.rest.agence.repository.ClientRepository;
import org.test.rest.agence.repository.HotelPartenaireRepository;
import org.test.rest.agence.repository.ReservationClientRepository;
import org.test.rest.agence.service.Agence;
import org.test.rest.agence.service.HotelRestClient;
import org.test.rest.common.dto.HotelDetailsResponse;
import org.test.rest.common.dto.HotelOfferSearchResult;
import org.test.rest.common.dto.ReservationRequest;
import org.test.rest.common.dto.ReservationResponse;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class AgenceWebController {
    
    private static final Logger logger = LoggerFactory.getLogger(AgenceWebController.class);
    
    private final HotelRestClient hotelRestClient;
    private final Agence agence;
    private final HotelPartenaireRepository hotelPartenaireRepository;
    private final ClientRepository clientRepository;
    private final ReservationClientRepository reservationClientRepository;
    
    @Autowired
    public AgenceWebController(HotelRestClient hotelRestClient, 
                              Agence agence,
                              HotelPartenaireRepository hotelPartenaireRepository,
                              ClientRepository clientRepository,
                              ReservationClientRepository reservationClientRepository) {
        this.hotelRestClient = hotelRestClient;
        this.agence = agence;
        this.hotelPartenaireRepository = hotelPartenaireRepository;
        this.clientRepository = clientRepository;
        this.reservationClientRepository = reservationClientRepository;
    }
    
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("agenceNom", agence.getNom());
        return "index";
    }
    
    @GetMapping("/recherche")
    public String rechercheForm(Model model) {
        model.addAttribute("agenceNom", agence.getNom());
        return "recherche";
    }
    
    @PostMapping("/recherche")
    public String rechercher(@RequestParam(required = false) String ville,
                            @RequestParam String dateDebut,
                            @RequestParam String dateFin,
                            @RequestParam(required = false) Float prixMin,
                            @RequestParam(required = false) Float prixMax,
                            @RequestParam(required = false) Integer etoile,
                            @RequestParam int nbrPersonnes,
                            Model model) {
        try {
            List<HotelPartenaire> hotels = ville != null && !ville.trim().isEmpty()
                    ? hotelPartenaireRepository.findByVille(ville)
                    : hotelPartenaireRepository.findAll();
            
            // Liste des offres enrichies avec les informations de l'hôtel
            List<Map<String, Object>> toutesLesOffres = new ArrayList<>();
            
            for (HotelPartenaire hotel : hotels) {
                // Synchroniser les métadonnées si elles ne sont pas encore disponibles
                if (hotel.getNom() == null || hotel.getToken() == null) {
                    try {
                        HotelDetailsResponse info = hotelRestClient.getHotelInfo(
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
                if (etoile != null) {
                    Integer hotelEtoile = hotel.getEtoile();
                    if (hotelEtoile == null || hotelEtoile < etoile) {
                        continue;
                    }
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
                    Map<String, Object> offreEnrichie = new HashMap<>();
                    offreEnrichie.put("offre", offre);
                    offreEnrichie.put("nomHotel", hotel.getNom());
                    offreEnrichie.put("adresseHotel", hotel.getAdresse());
                    offreEnrichie.put("villeHotel", hotel.getVille());
                    offreEnrichie.put("etoileHotel", hotel.getEtoile());
                    toutesLesOffres.add(offreEnrichie);
                }
            }
            
            model.addAttribute("agenceNom", agence.getNom());
            model.addAttribute("offres", toutesLesOffres);
            model.addAttribute("ville", ville);
            model.addAttribute("dateDebut", dateDebut);
            model.addAttribute("dateFin", dateFin);
            model.addAttribute("nbrPersonnes", nbrPersonnes);
            model.addAttribute("prixMin", prixMin);
            model.addAttribute("prixMax", prixMax);
            model.addAttribute("etoile", etoile);
            
            return "resultats";
        } catch (Exception e) {
            logger.error("Erreur lors de la recherche", e);
            model.addAttribute("agenceNom", agence.getNom());
            model.addAttribute("errorMessage", "Erreur lors de la recherche : " + e.getMessage());
            return "recherche";
        }
    }
    
    @GetMapping("/reserver")
    public String reserverForm(@RequestParam String chambreId,
                              @RequestParam String dateDebut,
                              @RequestParam String dateFin,
                              @RequestParam int nbrPersonnes,
                              @RequestParam float prix,
                              Model model) {
        model.addAttribute("agenceNom", agence.getNom());
        model.addAttribute("chambreId", chambreId);
        model.addAttribute("dateDebut", dateDebut);
        model.addAttribute("dateFin", dateFin);
        model.addAttribute("nbrPersonnes", nbrPersonnes);
        model.addAttribute("prix", prix);
        return "reserver";
    }
    
    @PostMapping("/reserver")
    public String effectuerReservation(@RequestParam String chambreId,
                                      @RequestParam String dateDebut,
                                      @RequestParam String dateFin,
                                      @RequestParam int nbrPersonnes,
                                      @RequestParam String nom,
                                      @RequestParam String prenom,
                                      @RequestParam String numeroTelephone,
                                      @RequestParam String numeroCarte,
                                      @RequestParam String dateExpiration,
                                      @RequestParam String cvv,
                                      Model model) {
        try {
            // Créer la requête de réservation
            ReservationRequest request = new ReservationRequest();
            request.setChambreId(chambreId);
            request.setDateDebut(dateDebut);
            request.setDateFin(dateFin);
            request.setNbrPersonnes(nbrPersonnes);
            request.setNom(nom);
            request.setPrenom(prenom);
            request.setNumeroTelephone(numeroTelephone);
            // Créer un token de paiement à partir des informations de la carte
            request.setTokenPaiement("CARTE_" + numeroCarte.substring(Math.max(0, numeroCarte.length() - 4)));
            
            // Trouver l'hôtel partenaire correspondant à la chambre
            HotelPartenaire hotelPartenaire = null;
            for (HotelPartenaire hotel : hotelPartenaireRepository.findAll()) {
                List<HotelOfferSearchResult> offres = hotelRestClient.searchAvailableRooms(
                        hotel.getUrl(), dateDebut, dateFin, nbrPersonnes, hotel.getToken());
                
                boolean found = offres.stream()
                        .anyMatch(offre -> offre.getIdChambre().equals(chambreId));
                
                if (found) {
                    hotelPartenaire = hotel;
                    break;
                }
            }
            
            if (hotelPartenaire == null) {
                model.addAttribute("agenceNom", agence.getNom());
                model.addAttribute("errorMessage", "Hôtel partenaire non trouvé");
                return "reserver";
            }
            
            // Mettre le token dans la requête
            request.setToken(hotelPartenaire.getToken());
            
            // Récupérer les détails de l'offre pour obtenir le numéro de chambre et le prix
            List<HotelOfferSearchResult> offres = hotelRestClient.searchAvailableRooms(
                    hotelPartenaire.getUrl(), dateDebut, dateFin, nbrPersonnes, hotelPartenaire.getToken());
            HotelOfferSearchResult offreChoisie = offres.stream()
                    .filter(offre -> offre.getIdChambre().equals(chambreId))
                    .findFirst()
                    .orElse(null);
            
            if (offreChoisie == null) {
                model.addAttribute("agenceNom", agence.getNom());
                model.addAttribute("errorMessage", "Offre non trouvée");
                return "reserver";
            }
            
            // Appeler le service REST de l'hôtel
            ReservationResponse response = hotelRestClient.makeReservation(
                    hotelPartenaire.getUrl(), request);
            
            if (response.isSuccess()) {
                // Créer ou récupérer le client
                Client client = clientRepository.findByNomAndPrenom(nom, prenom)
                        .orElse(Client.create(nom, prenom, numeroTelephone));
                
                if (client.getId() == 0) {
                    client = clientRepository.save(client);
                }
                
                // Enregistrer la réservation côté agence avec toutes les informations
                LocalDate dateDebutLocal = LocalDate.parse(dateDebut, DateTimeFormatter.ISO_DATE);
                LocalDate dateFinLocal = LocalDate.parse(dateFin, DateTimeFormatter.ISO_DATE);
                ReservationClient reservationClient = ReservationClient.create(
                        response.getReservationId(), hotelPartenaire, client, request.getTokenPaiement(),
                        chambreId, offreChoisie.getNumero(), dateDebutLocal, dateFinLocal,
                        nbrPersonnes, offreChoisie.getPrixFinal(), offreChoisie.getPrixBase(),
                        offreChoisie.getPourcentageReduction());
                reservationClientRepository.save(reservationClient);
                
                model.addAttribute("agenceNom", agence.getNom());
                model.addAttribute("reservationId", response.getReservationId());
                model.addAttribute("message", response.getMessage());
                return "confirmation";
            } else {
                model.addAttribute("agenceNom", agence.getNom());
                model.addAttribute("errorMessage", "Erreur lors de la réservation : " + response.getMessage());
                return "reserver";
            }
            
        } catch (Exception e) {
            logger.error("Erreur lors de la réservation", e);
            model.addAttribute("agenceNom", agence.getNom());
            model.addAttribute("errorMessage", "Erreur lors de la réservation : " + e.getMessage());
            return "reserver";
        }
    }
    
    @GetMapping("/mes-reservations")
    public String mesReservationsForm(Model model) {
        model.addAttribute("agenceNom", agence.getNom());
        return "mes-reservations";
    }
    
    @PostMapping("/mes-reservations")
    public String consulterReservations(@RequestParam(required = false) String reservationId,
                                       @RequestParam(required = false) String nom,
                                       @RequestParam(required = false) String prenom,
                                       Model model) {
        try {
            model.addAttribute("agenceNom", agence.getNom());
            List<ReservationClient> reservations = null;
            
            if (reservationId != null && !reservationId.trim().isEmpty()) {
                // Recherche par numéro de réservation
                Optional<ReservationClient> reservation = reservationClientRepository.findById(reservationId.trim());
                if (reservation.isPresent()) {
                    reservations = new ArrayList<>();
                    reservations.add(reservation.get());
                } else {
                    model.addAttribute("errorMessage", "Aucune réservation trouvée avec le numéro : " + reservationId);
                    return "mes-reservations";
                }
            } else if (nom != null && !nom.trim().isEmpty() && prenom != null && !prenom.trim().isEmpty()) {
                // Recherche par nom et prénom
                reservations = reservationClientRepository.findByClient_NomAndClient_Prenom(
                        nom.trim(), prenom.trim());
                if (reservations.isEmpty()) {
                    model.addAttribute("errorMessage", "Aucune réservation trouvée pour " + prenom + " " + nom);
                    return "mes-reservations";
                }
            } else {
                model.addAttribute("errorMessage", "Veuillez remplir soit le numéro de réservation, soit le nom et prénom");
                return "mes-reservations";
            }
            
            model.addAttribute("reservations", reservations);
            return "mes-reservations";
            
        } catch (Exception e) {
            logger.error("Erreur lors de la consultation des réservations", e);
            model.addAttribute("agenceNom", agence.getNom());
            model.addAttribute("errorMessage", "Erreur lors de la consultation : " + e.getMessage());
            return "mes-reservations";
        }
    }
}

