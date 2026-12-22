package tn.esprit.backend.dto;

import java.time.LocalDate;

import tn.esprit.backend.entity.ProjetDetaille;

public record ProjetDetailleDto(Long id, String description, String technologie,
                                Double coutProvisoire, LocalDate dateDebut) {
    public ProjetDetaille toEntity() {
        ProjetDetaille p = new ProjetDetaille();
        p.setId(id);
        p.setDescription(description);
        p.setTechnologie(technologie);
        p.setCoutProvisoire(coutProvisoire);
        p.setDateDebut(dateDebut);
        return p;
    }
}