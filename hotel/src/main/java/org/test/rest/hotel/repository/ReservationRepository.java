package org.test.rest.hotel.repository;

import org.test.rest.hotel.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, String> {
    List<Reservation> findByNomAndPrenom(String nom, String prenom);
    Optional<Reservation> findById(String id);
}

