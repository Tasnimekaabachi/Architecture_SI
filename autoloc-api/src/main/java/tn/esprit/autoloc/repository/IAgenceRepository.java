package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Agence;

import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    @Query("""
            select new tn.esprit.autoloc.repository.AgenceEmployesDTO(
                a.idAgence, a.nom, a.effectif, count(e))
            from Agence a left join a.employes e
            group by a.idAgence, a.nom, a.effectif
            """)
    List<AgenceEmployesDTO> findAllAvecNbEmployes();
}