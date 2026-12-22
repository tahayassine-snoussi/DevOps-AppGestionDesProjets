package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;

public record EquipeDto(Long id, String nom, String specialite, Ref entreprise) {

    public record Ref(Long id) {
    }

    public Equipe toEntity() {
        Equipe e = new Equipe();
        e.setId(id);
        e.setNom(nom);
        e.setSpecialite(specialite);
        if (entreprise != null) {
            Entreprise ent = new Entreprise();
            ent.setId(entreprise.id());
            e.setEntreprise(ent);
        }
        return e;
    }
}