package org.test.rest.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ComparateurSearchRequest {
    @JsonProperty("ville")
    private String ville;
    
    @JsonProperty("dateDebut")
    private String dateDebut;
    
    @JsonProperty("dateFin")
    private String dateFin;
    
    @JsonProperty("nbrPersonnes")
    private int nbrPersonnes;
    
    @JsonProperty("etoileMin")
    private int etoileMin;

    public ComparateurSearchRequest() {}

    public ComparateurSearchRequest(String ville, String dateDebut, String dateFin, 
                                   int nbrPersonnes, int etoileMin) {
        this.ville = ville;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.nbrPersonnes = nbrPersonnes;
        this.etoileMin = etoileMin;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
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

    public int getEtoileMin() {
        return etoileMin;
    }

    public void setEtoileMin(int etoileMin) {
        this.etoileMin = etoileMin;
    }
}

