package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CrudServicesTest {

    @Mock private IContratRepository contratRepository;
    @Mock private IEmployeRepository employeRepository;
    @Mock private IEquipementRepository equipementRepository;
    @Mock private IMaintenanceRepository maintenanceRepository;
    @Mock private IReservationRepository reservationRepository;
    @Mock private IPaiementRepository paiementRepository;

    @InjectMocks private ContratServiceImpl contratService;
    @InjectMocks private EmployeServiceImpl employeService;
    @InjectMocks private EquipementServiceImpl equipementService;
    @InjectMocks private MaintenanceServiceImpl maintenanceService;
    @InjectMocks private ReservationServiceImpl reservationService;
    @InjectMocks private PaiementServiceImpl paiementService;

    @Test
    void updateContrat() {
        Contrat existing = new Contrat();
        Contrat source = Contrat.builder().dateSignature(LocalDate.now())
                .montantTotal(BigDecimal.TEN).valide(true).build();
        when(contratRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(contratRepository.save(existing)).thenReturn(existing);

        assertTrue(contratService.update(1L, source).isValide());
    }

    @Test
    void updateEmploye() {
        Employe existing = new Employe();
        Employe source = Employe.builder().nom("Ali").prenom("Sami")
                .role(RoleEmploye.values()[0]).build();
        when(employeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeRepository.save(existing)).thenReturn(existing);

        assertEquals("Ali", employeService.update(1L, source).getNom());
    }

    @Test
    void updateEquipement() {
        Equipement existing = new Equipement();
        Equipement source = Equipement.builder().libelle("GPS").build();
        when(equipementRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(equipementRepository.save(existing)).thenReturn(existing);

        assertEquals("GPS", equipementService.update(1L, source).getLibelle());
    }

    @Test
    void updateMaintenance() {
        Maintenance existing = new Maintenance();
        Maintenance source = Maintenance.builder().dateDebut(LocalDate.now())
                .description("Vidange").build();
        when(maintenanceRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(maintenanceRepository.save(existing)).thenReturn(existing);

        assertEquals("Vidange", maintenanceService.update(1L, source).getDescription());
    }

    @Test
    void updateReservation() {
        LocalDate debut = LocalDate.of(2026, 1, 1);
        Reservation existing = new Reservation();
        Reservation source = Reservation.builder().dateDebut(debut).dateFin(debut.plusDays(2)).build();
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(reservationRepository.save(existing)).thenReturn(existing);

        assertEquals(debut, reservationService.update(1L, source).getDateDebut());
    }

    @Test
    void paiementIntrouvable() {
        when(paiementRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> paiementService.findById(9L));
    }
}