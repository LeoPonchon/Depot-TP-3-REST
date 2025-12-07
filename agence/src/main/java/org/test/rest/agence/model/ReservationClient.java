package org.test.rest.agence.model;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
public class ReservationClient {
    @Id
    private String id;

    @ManyToOne
    @JoinColumn(name = "hotel_partenaire_id")
    private HotelPartenaire hotel;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    private String token;
    private String chambreId;
    private String numeroChambre;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private int nbrPersonnes;
    private float prixFinal;
    private float prixBase;
    private float pourcentageReduction;

    protected ReservationClient() {
    }

    public ReservationClient(String id, HotelPartenaire hotel, Client client, String token,
                           String chambreId, String numeroChambre, LocalDate dateDebut, 
                           LocalDate dateFin, int nbrPersonnes, float prixFinal, 
                           float prixBase, float pourcentageReduction) {
        this.id = id;
        this.hotel = hotel;
        this.client = client;
        this.token = token;
        this.chambreId = chambreId;
        this.numeroChambre = numeroChambre;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.nbrPersonnes = nbrPersonnes;
        this.prixFinal = prixFinal;
        this.prixBase = prixBase;
        this.pourcentageReduction = pourcentageReduction;
    }

    public static ReservationClient create(String id, HotelPartenaire hotel, Client client, String token,
                                          String chambreId, String numeroChambre, LocalDate dateDebut,
                                          LocalDate dateFin, int nbrPersonnes, float prixFinal,
                                          float prixBase, float pourcentageReduction) {
        return new ReservationClient(id, hotel, client, token, chambreId, numeroChambre, 
                                   dateDebut, dateFin, nbrPersonnes, prixFinal, prixBase, pourcentageReduction);
    }

    public String getId() {
        return id;
    }

    public HotelPartenaire getHotel() {
        return hotel;
    }

    public Client getClient() {
        return client;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getChambreId() {
        return chambreId;
    }

    public void setChambreId(String chambreId) {
        this.chambreId = chambreId;
    }

    public String getNumeroChambre() {
        return numeroChambre;
    }

    public void setNumeroChambre(String numeroChambre) {
        this.numeroChambre = numeroChambre;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public int getNbrPersonnes() {
        return nbrPersonnes;
    }

    public void setNbrPersonnes(int nbrPersonnes) {
        this.nbrPersonnes = nbrPersonnes;
    }

    public float getPrixFinal() {
        return prixFinal;
    }

    public void setPrixFinal(float prixFinal) {
        this.prixFinal = prixFinal;
    }

    public float getPrixBase() {
        return prixBase;
    }

    public void setPrixBase(float prixBase) {
        this.prixBase = prixBase;
    }

    public float getPourcentageReduction() {
        return pourcentageReduction;
    }

    public void setPourcentageReduction(float pourcentageReduction) {
        this.pourcentageReduction = pourcentageReduction;
    }
}

