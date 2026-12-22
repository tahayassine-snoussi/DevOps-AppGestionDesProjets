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

import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock ProjetRepository repo;
    @InjectMocks ProjetServiceImpl service;

    @Test
    void crud() {
        Projet p = new Projet();
        when(repo.save(p)).thenReturn(p);
        when(repo.findById(1L)).thenReturn(Optional.of(p));
        when(repo.findAll()).thenReturn(List.of(p));

        assertSame(p, service.addProjet(p));
        assertSame(p, service.updateProjet(p));
        assertSame(p, service.getProjetById(1L));
        assertEquals(1, service.getAllProjets().size());
        service.deleteProjet(1L);
        verify(repo).deleteById(1L);
    }
}