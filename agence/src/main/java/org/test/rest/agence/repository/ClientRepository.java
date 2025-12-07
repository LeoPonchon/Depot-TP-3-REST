package org.test.rest.agence.repository;

import org.test.rest.agence.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Integer> {
    Optional<Client> findByNomAndPrenom(String nom, String prenom);
}

