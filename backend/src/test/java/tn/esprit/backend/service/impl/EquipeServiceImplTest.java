package tn.esprit.backend.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.esprit.backend.entity.*;
import tn.esprit.backend.repository.*;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock EquipeRepository repo;
    @Mock EntrepriseRepository entrepriseRepo;
    @Mock ProjetRepository projetRepo;
    @InjectMocks EquipeServiceImpl service;

    @Test
    void crud() {
        Equipe e = new Equipe();
        when(repo.save(e)).thenReturn(e);
        when(repo.findById(1L)).thenReturn(Optional.of(e));
        when(repo.findAll()).thenReturn(List.of(e));
        when(repo.findByEntrepriseId(2L)).thenReturn(List.of(e));

        assertSame(e, service.addEquipe(e));
        assertSame(e, service.updateEquipe(e));
        assertSame(e, service.getEquipeById(1L));
        assertEquals(1, service.getAllEquipes().size());
        assertEquals(1, service.getEquipesByEntreprise(2L).size());
        service.deleteEquipe(1L);
        verify(repo).deleteById(1L);
    }

    @Test
    void assignations() {
        Equipe e = new Equipe();
        Entreprise ent = new Entreprise();
        Projet p = new Projet();
        when(repo.findById(1L)).thenReturn(Optional.of(e));
        when(entrepriseRepo.findById(2L)).thenReturn(Optional.of(ent));
        when(projetRepo.findById(3L)).thenReturn(Optional.of(p));
        when(repo.save(e)).thenReturn(e);

        assertSame(ent, service.assignEquipeToEntreprise(1L, 2L).getEntreprise());
        assertTrue(service.assignEquipeToProjet(1L, 3L).getProjets().contains(p));
    }
}