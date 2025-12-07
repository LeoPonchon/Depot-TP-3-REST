package org.test.rest.agence.repository;

import org.test.rest.agence.model.Client;
import org.test.rest.agence.model.ReservationClient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationClientRepository extends JpaRepository<ReservationClient, String> {
    List<ReservationClient> findByClient(Client client);
    List<ReservationClient> findByClient_NomAndClient_Prenom(String nom, String prenom);
    Optional<ReservationClient> findById(String id);
}

