package org.test.rest.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class HotelDetailsResponse {
    @JsonProperty("nom")
    private String nom;
    
    @JsonProperty("ville")
    private String ville;
    
    @JsonProperty("marque")
    private String marque;
    
    @JsonProperty("pays")
    private String pays;
    
    @JsonProperty("adresse")
    private String adresse;
    
    @JsonProperty("coordonneesGps")
    private String coordonneesGps;
    
    @JsonProperty("etoile")
    private int etoile;
    
    @JsonProperty("token")
    private String token;

    public HotelDetailsResponse() {}

    public HotelDetailsResponse(String nom, String ville, String marque, String pays, 
                               String adresse, String coordonneesGps, int etoile, String token) {
        this.nom = nom;
        this.ville = ville;
        this.marque = marque;
        this.pays = pays;
        this.adresse = adresse;
        this.coordonneesGps = coordonneesGps;
        this.etoile = etoile;
        this.token = token;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getMarque() {
        return marque;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public String getPays() {
        return pays;
    }

    public void setPays(String pays) {
        this.pays = pays;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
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

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}

