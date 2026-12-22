package tn.esprit.backend;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Entreprise;

class EntrepriseEntityTest {

    @Test
    void entityCanBeCreated() {
        assertNotNull(new Entreprise());
    }
}