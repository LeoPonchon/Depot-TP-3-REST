package org.test.rest.hotel.repository;

import org.test.rest.hotel.model.Chambre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChambreRepository extends JpaRepository<Chambre, String> {
    
    @Query("SELECT c FROM Chambre c WHERE c.nombreLits >= :nbrPersonnes " +
           "AND c.id NOT IN (" +
           "SELECT r.chambre.id FROM Reservation r " +
           "WHERE (r.dateDebut <= :dateFin AND r.dateFin >= :dateDebut)" +
           ")")
    List<Chambre> findAvailableChambres(@Param("dateDebut") LocalDate dateDebut,
                                        @Param("dateFin") LocalDate dateFin,
                                        @Param("nbrPersonnes") int nbrPersonnes);
    
    @Query("SELECT c FROM Chambre c WHERE c.id = :chambreId " +
           "AND c.nombreLits >= :nbrPersonnes " +
           "AND c.id NOT IN (" +
           "SELECT r.chambre.id FROM Reservation r " +
           "WHERE (r.dateDebut <= :dateFin AND r.dateFin >= :dateDebut)" +
           ")")
    Optional<Chambre> findAvailable(@Param("chambreId") String chambreId,
                                    @Param("dateDebut") LocalDate dateDebut,
                                    @Param("dateFin") LocalDate dateFin,
                                    @Param("nbrPersonnes") int nbrPersonnes);
    
    Optional<Chambre> findByNumero(String numero);
}

