package org.test.rest.hotel.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class StayPeriodValidator {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public static DatesValide parseDates(String dateDebutStr, String dateFinStr) {
        if (dateDebutStr == null || dateFinStr == null) {
            throw new IllegalArgumentException("Les dates de début et de fin sont obligatoires");
        }
        
        LocalDate dateDebut;
        LocalDate dateFin;
        
        try {
            dateDebut = LocalDate.parse(dateDebutStr, DATE_FORMATTER);
            dateFin = LocalDate.parse(dateFinStr, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format de date invalide. Utilisez yyyy-MM-dd", e);
        }
        
        if (dateDebut.isAfter(dateFin)) {
            throw new IllegalArgumentException("La date de début doit être antérieure à la date de fin");
        }
        
        if (dateDebut.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La date de début ne peut pas être dans le passé");
        }
        
        long nombreNuits = java.time.temporal.ChronoUnit.DAYS.between(dateDebut, dateFin);
        if (nombreNuits <= 0) {
            throw new IllegalArgumentException("La durée du séjour doit être d'au moins une nuit");
        }
        
        return new DatesValide(dateDebut, dateFin, (int) nombreNuits);
    }
    
    public static class DatesValide {
        private final LocalDate dateDebut;
        private final LocalDate dateFin;
        private final int nombreNuits;
        
        public DatesValide(LocalDate dateDebut, LocalDate dateFin, int nombreNuits) {
            this.dateDebut = dateDebut;
            this.dateFin = dateFin;
            this.nombreNuits = nombreNuits;
        }
        
        public LocalDate getDateDebut() {
            return dateDebut;
        }
        
        public LocalDate getDateFin() {
            return dateFin;
        }
        
        public int getNombreNuits() {
            return nombreNuits;
        }
    }
}

