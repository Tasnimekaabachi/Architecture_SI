package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.*;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehiculeServiceImplTest {

    @Mock private IVehiculeRepository repository;
    @Mock private IAgenceRepository agenceRepository;
    @Mock private IEquipementRepository equipementRepository;

    private VehiculeServiceImpl service;

    @BeforeEach
    void setUp() {
        Map<String, OffreStrategy> strategies = Map.of(
                "STANDARD", new StandardOffre(),
                "WEEKEND", new WeekendOffre(),
                "LONGUE_DUREE", new LongueDureeOffre());
        service = new VehiculeServiceImpl(repository, strategies, agenceRepository, equipementRepository);
    }

    private Vehicule vehicule() {
        return Vehicule.builder().immatriculation("123TU1").marque("Toyota").modele("Yaris")
                .tarifJournalier(new BigDecimal("100")).build();
    }

    @Test
    void calculTarifParOffre() {
        assertEquals(300.0, service.calculTarif(vehicule(), 3, VehiculeOffre.STANDARD), 0.001);
        assertEquals(240.0, service.calculTarif(vehicule(), 3, VehiculeOffre.WEEKEND), 0.001);
        assertEquals(2850.0, service.calculTarif(vehicule(), 40, VehiculeOffre.LONGUE_DUREE), 0.001);
    }

    @Test
    void updateVehicule() {
        Vehicule existing = new Vehicule();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        assertEquals("Toyota", service.update(1L, vehicule()).getMarque());
    }

    @Test
    void affecterPuisDesaffecterAgence() {
        Vehicule v = vehicule();
        Agence agence = new Agence();
        when(repository.findById(1L)).thenReturn(Optional.of(v));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agence));
        when(repository.save(v)).thenReturn(v);

        assertSame(agence, service.affecterAgence(1L, 2L).getAgence());
        service.desaffecterAgence(1L);
        assertNull(v.getAgence());
    }

    @Test
    void affecterEquipement() {
        Vehicule v = vehicule();
        Equipement equipement = new Equipement();
        when(repository.findById(1L)).thenReturn(Optional.of(v));
        when(equipementRepository.findById(2L)).thenReturn(Optional.of(equipement));
        when(repository.save(v)).thenReturn(v);

        assertTrue(service.affecterEquipement(1L, 2L).getEquipements().contains(equipement));
    }

    @Test
    void affectationAvecCibleIntrouvable() {
        when(repository.findById(1L)).thenReturn(Optional.of(vehicule()));

        assertThrows(ResourceNotFoundException.class, () -> service.affecterAgence(1L, 9L));
        assertThrows(ResourceNotFoundException.class, () -> service.affecterEquipement(1L, 9L));
    }
}