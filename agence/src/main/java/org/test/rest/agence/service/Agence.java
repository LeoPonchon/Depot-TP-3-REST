package org.test.rest.agence.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class Agence {
    @Value("${agence.nom}")
    private String nom;
    
    @Value("${agence.login}")
    private String login;
    
    @Value("${agence.motDePasse}")
    private String motDePasse;

    public String getNom() {
        return nom;
    }

    public String getLogin() {
        return login;
    }

    public String getMotDePasse() {
        return motDePasse;
    }
}

