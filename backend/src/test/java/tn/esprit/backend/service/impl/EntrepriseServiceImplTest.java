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

import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock EntrepriseRepository repo;
    @InjectMocks EntrepriseServiceImpl service;

    @Test
    void crud() {
        Entreprise e = new Entreprise();
        when(repo.save(e)).thenReturn(e);
        when(repo.findById(1L)).thenReturn(Optional.of(e));
        when(repo.findAll()).thenReturn(List.of(e));

        assertSame(e, service.addEntreprise(e));
        assertSame(e, service.updateEntreprise(e));
        assertSame(e, service.getEntrepriseById(1L));
        assertEquals(1, service.getAllEntreprises().size());
        service.deleteEntreprise(1L);
        verify(repo).deleteById(1L);
    }
}