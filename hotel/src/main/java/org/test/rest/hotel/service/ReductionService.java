package org.test.rest.hotel.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.test.rest.hotel.model.AgencePartenaire;
import org.test.rest.hotel.repository.AgencePartenaireRepository;

import java.util.Optional;

@Service
public class ReductionService {
    
    private final AgencePartenaireRepository agencePartenaireRepository;
    
    @Autowired
    public ReductionService(AgencePartenaireRepository agencePartenaireRepository) {
        this.agencePartenaireRepository = agencePartenaireRepository;
    }
    
    public PrixAvecReduction calculerPrix(String token, float prixBase) {
        float reduction = 0.0f;
        if (token != null) {
            Optional<AgencePartenaire> agence = agencePartenaireRepository.findByToken(token);
            if (agence.isPresent()) {
                reduction = agence.get().getReduction();
            }
        }
        
        float prixAvecReduction = prixBase * (1 - reduction / 100.0f);
        return new PrixAvecReduction(prixBase, prixAvecReduction, reduction);
    }
    
    public static class PrixAvecReduction {
        private final float prixBase;
        private final float prixAvecReduction;
        private final float pourcentageReduction;
        
        public PrixAvecReduction(float prixBase, float prixAvecReduction, float pourcentageReduction) {
            this.prixBase = prixBase;
            this.prixAvecReduction = prixAvecReduction;
            this.pourcentageReduction = pourcentageReduction;
        }
        
        public float getPrixBase() {
            return prixBase;
        }
        
        public float getPrixAvecReduction() {
            return prixAvecReduction;
        }
        
        public float getPourcentageReduction() {
            return pourcentageReduction;
        }
    }
}

