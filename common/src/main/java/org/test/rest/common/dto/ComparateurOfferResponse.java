package org.test.rest.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ComparateurOfferResponse {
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
    private int etoile;
    
    @JsonProperty("nombreLits")
    private int nombreLits;
    
    @JsonProperty("prix")
    private float prix;
    
    @JsonProperty("nomAgence")
    private String nomAgence;
    
    @JsonProperty("imageUrl")
    private String imageUrl;

    public ComparateurOfferResponse() {}

    public ComparateurOfferResponse(String nomHotel, String adresse, String pays, String ville,
                                   String coordonneesGps, int etoile, int nombreLits, 
                                   float prix, String nomAgence, String imageUrl) {
        this.nomHotel = nomHotel;
        this.adresse = adresse;
        this.pays = pays;
        this.ville = ville;
        this.coordonneesGps = coordonneesGps;
        this.etoile = etoile;
        this.nombreLits = nombreLits;
        this.prix = prix;
        this.nomAgence = nomAgence;
        this.imageUrl = imageUrl;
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

    public int getEtoile() {
        return etoile;
    }

    public void setEtoile(int etoile) {
        this.etoile = etoile;
    }

    public int getNombreLits() {
        return nombreLits;
    }

    public void setNombreLits(int nombreLits) {
        this.nombreLits = nombreLits;
    }

    public float getPrix() {
        return prix;
    }

    public void setPrix(float prix) {
        this.prix = prix;
    }

    public String getNomAgence() {
        return nomAgence;
    }

    public void setNomAgence(String nomAgence) {
        this.nomAgence = nomAgence;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}

