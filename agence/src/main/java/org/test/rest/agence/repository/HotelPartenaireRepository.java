package org.test.rest.agence.repository;

import org.test.rest.agence.model.HotelPartenaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HotelPartenaireRepository extends JpaRepository<HotelPartenaire, Integer> {
    List<HotelPartenaire> findByVille(String ville);
    List<HotelPartenaire> findAll();
}

