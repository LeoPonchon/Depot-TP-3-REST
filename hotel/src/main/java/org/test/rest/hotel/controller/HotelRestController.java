package org.test.rest.hotel.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.test.rest.common.dto.*;
import org.test.rest.hotel.model.AgencePartenaire;
import org.test.rest.hotel.model.Chambre;
import org.test.rest.hotel.model.Reservation;
import org.test.rest.hotel.repository.AgencePartenaireRepository;
import org.test.rest.hotel.repository.ChambreRepository;
import org.test.rest.hotel.repository.ReservationRepository;
import org.test.rest.hotel.service.Hotel;
import org.test.rest.hotel.service.ReductionService;
import org.test.rest.hotel.util.StayPeriodValidator;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/hotel")
public class HotelRestController {
    
    private static final Logger logger = LoggerFactory.getLogger(HotelRestController.class);
    
    private final AgencePartenaireRepository agencePartenaireRepository;
    private final ChambreRepository chambreRepository;
    private final ReservationRepository reservationRepository;
    private final ReductionService reductionService;
    private final Hotel currentHotel;
    
    @Value("${server.port:9001}")
    private int serverPort;
    
    @Autowired
    public HotelRestController(AgencePartenaireRepository agencePartenaireRepository,
                               ChambreRepository chambreRepository,
                               ReservationRepository reservationRepository,
                               ReductionService reductionService,
                               Hotel currentHotel) {
        this.agencePartenaireRepository = agencePartenaireRepository;
        this.chambreRepository = chambreRepository;
        this.reservationRepository = reservationRepository;
        this.reductionService = reductionService;
        this.currentHotel = currentHotel;
    }
    
    /**
     * Service web 1 : Consulter les disponibilités par les agences partenaires
     * GET /api/hotel/disponibilites?dateDebut=...&dateFin=...&nbrPersonnes=...&token=...
     */
    @GetMapping("/disponibilites")
    public ResponseEntity<?> consulterDisponibilites(
            @RequestParam String dateDebut,
            @RequestParam String dateFin,
            @RequestParam int nbrPersonnes,
            @RequestHeader(value = "X-Agency-Token", required = false) String token) {
        
        try {
            // Validation du token si fourni
            if (token != null) {
                Optional<AgencePartenaire> agence = agencePartenaireRepository.findByToken(token);
                if (!agence.isPresent()) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(new ErrorResponse("UNAUTHORIZED", "Token d'agence invalide", 401));
                }
            }
            
            // Validation des dates
            StayPeriodValidator.DatesValide periode = StayPeriodValidator.parseDates(dateDebut, dateFin);
            
            // Recherche des chambres disponibles
            List<Chambre> chambresDisponibles = chambreRepository.findAvailableChambres(
                    periode.getDateDebut(), periode.getDateFin(), nbrPersonnes);
            
            // Conversion en DTOs avec calcul des prix
            List<HotelOfferSearchResult> offres = chambresDisponibles.stream()
                    .map(chambre -> toOffre(chambre, periode.getNombreNuits(), token))
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(offres);
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("BAD_REQUEST", e.getMessage(), 400));
        } catch (Exception e) {
            logger.error("Erreur lors de la consultation des disponibilités", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("INTERNAL_ERROR", "Erreur serveur", 500));
        }
    }
    
    /**
     * Service web 2 : Effectuer une réservation
     * POST /api/hotel/reservations
     */
    @PostMapping("/reservations")
    public ResponseEntity<?> effectuerReservation(@RequestBody  ReservationRequest request) {
        try {
            // Validation du token
            if (request.getToken() == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ErrorResponse("UNAUTHORIZED", "Token d'agence requis", 401));
            }
            
            Optional<AgencePartenaire> agence = agencePartenaireRepository.findByToken(request.getToken());
            if (!agence.isPresent()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ErrorResponse("UNAUTHORIZED", "Token d'agence invalide", 401));
            }
            
            // Validation des dates
            StayPeriodValidator.DatesValide periode = StayPeriodValidator.parseDates(
                    request.getDateDebut(), request.getDateFin());
            
            // Vérification de la disponibilité de la chambre
            Optional<Chambre> chambreOpt = chambreRepository.findAvailable(
                    request.getChambreId(), periode.getDateDebut(), periode.getDateFin(), request.getNbrPersonnes());
            
            if (!chambreOpt.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(new ErrorResponse("CONFLICT", "Chambre non disponible pour la période demandée", 409));
            }
            
            Chambre chambre = chambreOpt.get();
            
            // Calcul du prix avec réduction
            ReductionService.PrixAvecReduction prix = reductionService.calculerPrix(
                    request.getToken(), chambre.getPrixParNuit() * periode.getNombreNuits());
            
            // Création de la réservation
            String reservationId = UUID.randomUUID().toString();
            Reservation reservation = new Reservation(
                    reservationId, chambre, agence.get().getNom(), request.getNom(), request.getPrenom(),
                    request.getNumeroTelephone(), request.getTokenPaiement(), periode.getDateDebut(),
                    periode.getDateFin(), periode.getNombreNuits(), request.getNbrPersonnes(),
                    prix.getPrixBase(), prix.getPrixAvecReduction(), prix.getPourcentageReduction());
            
            reservationRepository.save(reservation);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ReservationResponse(reservationId, "Réservation confirmée avec succès", true));
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("BAD_REQUEST", e.getMessage(), 400));
        } catch (Exception e) {
            logger.error("Erreur lors de la réservation", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("INTERNAL_ERROR", "Erreur serveur", 500));
        }
    }
    
    /**
     * Récupérer les informations de l'hôtel
     * GET /api/hotel/info?nomAgence=...&motDePasse=...
     */
    @GetMapping("/info")
    public ResponseEntity<?> getHotelInfo(
            @RequestParam String nomAgence,
            @RequestParam String motDePasse) {
        
        Optional<AgencePartenaire> agence = agencePartenaireRepository.findAuthorized(nomAgence, motDePasse);
        if (!agence.isPresent()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("UNAUTHORIZED", "Identifiants invalides", 401));
        }
        
        HotelDetailsResponse response = new HotelDetailsResponse(
                currentHotel.getNom(), currentHotel.getVille(), currentHotel.getMarque(),
                currentHotel.getPays(), currentHotel.getAdresse(), currentHotel.getCoordonneesGps(),
                currentHotel.getEtoile(), agence.get().getToken());
        
        return ResponseEntity.ok(response);
    }
    
    private HotelOfferSearchResult toOffre(Chambre chambre, int nombreNuits, String token) {
        float prixBase = chambre.getPrixParNuit() * nombreNuits;
        ReductionService.PrixAvecReduction prix = reductionService.calculerPrix(token, prixBase);
        
        // Construction de l'URL de l'image (relative ou absolue selon le besoin)
        String imageUrl = chambre.getImageUrl();
        if (!imageUrl.startsWith("http")) {
            imageUrl = String.format("http://localhost:%d%s", serverPort, imageUrl);
        }
        
        return new HotelOfferSearchResult(
                chambre.getId(), chambre.getNumero(), chambre.getNombreLits(),
                chambre.getSuperficie(), chambre.isTerrasse(), prix.getPrixBase(),
                prix.getPrixAvecReduction(), prix.getPourcentageReduction(), imageUrl);
    }
}

