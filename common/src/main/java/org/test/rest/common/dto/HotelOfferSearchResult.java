package org.test.rest.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class HotelOfferSearchResult {
    @JsonProperty("idChambre")
    private String idChambre;
    
    @JsonProperty("numero")
    private String numero;
    
    @JsonProperty("nombreLitsProposes")
    private int nombreLitsProposes;
    
    @JsonProperty("superficie")
    private float superficie;
    
    @JsonProperty("terrasse")
    private boolean terrasse;
    
    @JsonProperty("prixBase")
    private float prixBase;
    
    @JsonProperty("prixFinal")
    private float prixFinal;
    
    @JsonProperty("pourcentageReduction")
    private float pourcentageReduction;
    
    @JsonProperty("imageUrl")
    private String imageUrl;

    public HotelOfferSearchResult() {}

    public HotelOfferSearchResult(String idChambre, String numero, int nombreLitsProposes, 
                                  float superficie, boolean terrasse, float prixBase, 
                                  float prixFinal, float pourcentageReduction, String imageUrl) {
        this.idChambre = idChambre;
        this.numero = numero;
        this.nombreLitsProposes = nombreLitsProposes;
        this.superficie = superficie;
        this.terrasse = terrasse;
        this.prixBase = prixBase;
        this.prixFinal = prixFinal;
        this.pourcentageReduction = pourcentageReduction;
        this.imageUrl = imageUrl;
    }

    public String getIdChambre() {
        return idChambre;
    }

    public void setIdChambre(String idChambre) {
        this.idChambre = idChambre;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public int getNombreLitsProposes() {
        return nombreLitsProposes;
    }

    public void setNombreLitsProposes(int nombreLitsProposes) {
        this.nombreLitsProposes = nombreLitsProposes;
    }

    public float getSuperficie() {
        return superficie;
    }

    public void setSuperficie(float superficie) {
        this.superficie = superficie;
    }

    public boolean isTerrasse() {
        return terrasse;
    }

    public void setTerrasse(boolean terrasse) {
        this.terrasse = terrasse;
    }

    public float getPrixBase() {
        return prixBase;
    }

    public void setPrixBase(float prixBase) {
        this.prixBase = prixBase;
    }

    public float getPrixFinal() {
        return prixFinal;
    }

    public void setPrixFinal(float prixFinal) {
        this.prixFinal = prixFinal;
    }

    public float getPourcentageReduction() {
        return pourcentageReduction;
    }

    public void setPourcentageReduction(float pourcentageReduction) {
        this.pourcentageReduction = pourcentageReduction;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}

