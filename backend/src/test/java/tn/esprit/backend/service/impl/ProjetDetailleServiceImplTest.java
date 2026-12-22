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
class ProjetDetailleServiceImplTest {

    @Mock ProjetDetailleRepository repo;
    @Mock ProjetRepository projetRepo;
    @InjectMocks ProjetDetailleServiceImpl service;

    @Test
    void crudEtAssignation() {
        ProjetDetaille d = new ProjetDetaille();
        Projet p = new Projet();
        when(repo.save(d)).thenReturn(d);
        when(repo.findById(1L)).thenReturn(Optional.of(d));
        when(repo.findAll()).thenReturn(List.of(d));
        when(repo.findByProjetId(2L)).thenReturn(List.of(d));
        when(projetRepo.findById(2L)).thenReturn(Optional.of(p));

        assertSame(d, service.addProjetDetaille(d));
        assertSame(d, service.updateProjetDetaille(d));
        assertSame(d, service.getProjetDetailleById(1L));
        assertEquals(1, service.getAllProjetsDetailles().size());
        assertEquals(1, service.getProjetDetaillesByProjet(2L).size());
        assertSame(p, service.assignProjetDetailleToProjet(1L, 2L).getProjet());
        service.deleteProjetDetaille(1L);
        verify(repo).deleteById(1L);
    }
}