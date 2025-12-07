package org.test.rest.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO enrichi retourné par l'API REST de l'agence
 * Contient les informations de l'offre + les informations complètes de l'hôtel
 */
public class AgenceOfferResponse {
    @JsonProperty("offre")
    private HotelOfferSearchResult offre;
    
    @JsonProperty("nomHotel")
    private String nomHotel;
    
    @JsonProperty("adresse")
    private String adresse;
    
    @JsonProperty("pays")
    private String pays;
    
    @JsonProperty("ville")
    private String ville;
    
    @JsonProperty("coordonneesGps")
    private String coordonneesGps;
    
    @JsonProperty("etoile")
    private Integer etoile;
    
    @JsonProperty("marque")
    private String marque;

    public AgenceOfferResponse() {}

    public AgenceOfferResponse(HotelOfferSearchResult offre, String nomHotel, String adresse,
                              String pays, String ville, String coordonneesGps, Integer etoile, String marque) {
        this.offre = offre;
        this.nomHotel = nomHotel;
        this.adresse = adresse;
        this.pays = pays;
        this.ville = ville;
        this.coordonneesGps = coordonneesGps;
        this.etoile = etoile;
        this.marque = marque;
    }

    public HotelOfferSearchResult getOffre() {
        return offre;
    }

    public void setOffre(HotelOfferSearchResult offre) {
        this.offre = offre;
    }

    public String getNomHotel() {
        return nomHotel;
    }

    public void setNomHotel(String nomHotel) {
        this.nomHotel = nomHotel;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getPays() {
        return pays;
    }

    public void setPays(String pays) {
        this.pays = pays;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getCoordonneesGps() {
        return coordonneesGps;
    }

    public void setCoordonneesGps(String coordonneesGps) {
        this.coordonneesGps = coordonneesGps;
    }

    public Integer getEtoile() {
        return etoile;
    }

    public void setEtoile(Integer etoile) {
        this.etoile = etoile;
    }

    public String getMarque() {
        return marque;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }
}

