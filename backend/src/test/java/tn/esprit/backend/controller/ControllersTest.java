package tn.esprit.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import tn.esprit.backend.dto.*;
import tn.esprit.backend.entity.*;
import tn.esprit.backend.service.*;

class ControllersTest {

    @Test
    void entreprise() {
        IEntrepriseService s = mock(IEntrepriseService.class);
        EntrepriseController c = new EntrepriseController(s);
        EntrepriseDto dto = new EntrepriseDto(1L, "ACME", "Tunis");
        c.addEntreprise(dto);
        c.updateEntreprise(dto);
        c.getEntrepriseById(1L);
        c.getAllEntreprises();
        c.deleteEntreprise(1L);
        verify(s).addEntreprise(any(Entreprise.class));
        verify(s).updateEntreprise(any(Entreprise.class));
        verify(s).getEntrepriseById(1L);
        verify(s).getAllEntreprises();
        verify(s).deleteEntreprise(1L);
    }

    @Test
    void equipe() {
        IEquipeService s = mock(IEquipeService.class);
        EquipeController c = new EquipeController(s);
        c.addEquipe(new EquipeDto(1L, "A", "Java", new EquipeDto.Ref(2L)));
        c.updateEquipe(new EquipeDto(1L, "A", "Java", null));
        c.getEquipeById(1L);
        c.getAllEquipes();
        c.getEquipesByEntreprise(2L);
        c.assignEquipeToEntreprise(1L, 2L);
        c.assignEquipeToProjet(1L, 3L);
        c.deleteEquipe(1L);
        verify(s).addEquipe(any(Equipe.class));
        verify(s).updateEquipe(any(Equipe.class));
        verify(s).getEquipeById(1L);
        verify(s).getAllEquipes();
        verify(s).getEquipesByEntreprise(2L);
        verify(s).assignEquipeToEntreprise(1L, 2L);
        verify(s).assignEquipeToProjet(1L, 3L);
        verify(s).deleteEquipe(1L);
    }

    @Test
    void projet() {
        IProjetService s = mock(IProjetService.class);
        ProjetController c = new ProjetController(s);
        ProjetDto dto = new ProjetDto(1L, "DevOps");
        c.addProjet(dto);
        c.updateProjet(dto);
        c.getProjetById(1L);
        c.getAllProjets();
        c.deleteProjet(1L);
        verify(s).addProjet(any(Projet.class));
        verify(s).updateProjet(any(Projet.class));
        verify(s).getProjetById(1L);
        verify(s).getAllProjets();
        verify(s).deleteProjet(1L);
    }

    @Test
    void projetDetaille() {
        IProjetDetailleService s = mock(IProjetDetailleService.class);
        ProjetDetailleController c = new ProjetDetailleController(s);
        ProjetDetailleDto dto = new ProjetDetailleDto(1L, "d", "Java", 10.0, null);
        c.addProjetDetaille(dto);
        c.updateProjetDetaille(dto);
        c.getProjetDetailleById(1L);
        c.getAllProjetsDetailles();
        c.getProjetDetaillesByProjet(2L);
        c.assignProjetDetailleToProjet(1L, 2L);
        c.deleteProjetDetaille(1L);
        verify(s).addProjetDetaille(any(ProjetDetaille.class));
        verify(s).updateProjetDetaille(any(ProjetDetaille.class));
        verify(s).getProjetDetailleById(1L);
        verify(s).getAllProjetsDetailles();
        verify(s).getProjetDetaillesByProjet(2L);
        verify(s).assignProjetDetailleToProjet(1L, 2L);
        verify(s).deleteProjetDetaille(1L);
    }
}