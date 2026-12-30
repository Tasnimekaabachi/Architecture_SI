package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BasicAgenceServiceImplTest {

    @Mock
    private IAgenceRepository repository;

    @InjectMocks
    private BasicAgenceServiceImpl service;

    private Agence agence() {
        return Agence.builder().nom("A").adresse("Rue")
                .ville("Tunis").telephone("71000000").build();
    }

    @Test
    void createEtFindAll() {
        Agence a = agence();
        when(repository.save(a)).thenReturn(a);
        when(repository.findAll()).thenReturn(List.of(a));

        assertSame(a, service.create(a));
        assertEquals(1, service.findAll().size());
    }

    @Test
    void updateAgence() {
        Agence existing = agence();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        assertSame(existing, service.update(1L, agence()));
    }

    @Test
    void deleteExistantEtIntrouvable() {
        when(repository.existsById(1L)).thenReturn(true);
        when(repository.existsById(9L)).thenReturn(false);

        service.deleteById(1L);

        verify(repository).deleteById(1L);
        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(9L));
    }
}