package org.test.rest.hotel.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.test.rest.hotel.service.Hotel;

@Configuration
public class HotelConfiguration {
    private final Logger logger = LoggerFactory.getLogger(HotelConfiguration.class);

    @Bean
    public Hotel currentHotel(@Value("${hotel.instance.formatedName}") String formatedName,
                              @Value("${hotel.instance.nom}") String nom,
                              @Value("${hotel.instance.marque}") String marque,
                              @Value("${hotel.instance.pays}") String pays,
                              @Value("${hotel.instance.ville}") String ville,
                              @Value("${hotel.instance.adresse}") String adresse,
                              @Value("${hotel.instance.coordonneeGps}") String coordonneesGps,
                              @Value("${hotel.instance.etoile}") int etoile) {
        Hotel hotel = Hotel.of(formatedName, nom, marque, pays, ville, adresse, coordonneesGps, etoile);
        logger.info("Instance de l'hôtel '{}' ({}) initialisée pour la ville de {}", 
                    hotel.getNom(), hotel.getFormatedName(), hotel.getVille());
        return hotel;
    }
}

