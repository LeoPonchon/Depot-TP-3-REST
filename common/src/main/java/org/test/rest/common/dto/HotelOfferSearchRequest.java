package org.test.rest.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class HotelOfferSearchRequest {
    @JsonProperty("dateDebut")
    private String dateDebut;
    
    @JsonProperty("dateFin")
    private String dateFin;
    
    @JsonProperty("nbrPersonnes")
    private int nbrPersonnes;
    
    @JsonProperty("token")
    private String token;

    public HotelOfferSearchRequest() {}

    public HotelOfferSearchRequest(String dateDebut, String dateFin, int nbrPersonnes, String token) {
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.nbrPersonnes = nbrPersonnes;
        this.token = token;
    }

    public String getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(String dateDebut) {
        this.dateDebut = dateDebut;
    }

    public String getDateFin() {
        return dateFin;
    }

    public void setDateFin(String dateFin) {
        this.dateFin = dateFin;
    }

    public int getNbrPersonnes() {
        return nbrPersonnes;
    }

    public void setNbrPersonnes(int nbrPersonnes) {
        this.nbrPersonnes = nbrPersonnes;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}

