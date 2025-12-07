package org.test.rest.hotel.repository;

import org.test.rest.hotel.model.AgencePartenaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AgencePartenaireRepository extends JpaRepository<AgencePartenaire, String> {
    
    @Query("SELECT a FROM AgencePartenaire a WHERE a.nom = :nom AND a.motDePasse = :motDePasse")
    Optional<AgencePartenaire> findAuthorized(@Param("nom") String nom, @Param("motDePasse") String motDePasse);
    
    Optional<AgencePartenaire> findByToken(String token);
    
    Optional<AgencePartenaire> findByNom(String nom);
}

