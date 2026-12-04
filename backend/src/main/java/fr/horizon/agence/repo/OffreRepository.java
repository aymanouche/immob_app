package fr.horizon.agence.repo;

import fr.horizon.agence.domain.Offre;
import fr.horizon.agence.domain.StatutOffre;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface OffreRepository extends JpaRepository<Offre, Long> {

    boolean existsByBienId(Long bienId);

    boolean existsByClientId(Long clientId);

    boolean existsByBienIdAndClientIdAndStatutIn(Long bienId, Long clientId, Collection<StatutOffre> statuts);

    List<Offre> findByBienIdAndStatutIn(Long bienId, Collection<StatutOffre> statuts);

    @Query("""
            SELECT o FROM Offre o
            WHERE (:statut IS NULL OR o.statut = :statut)
              AND (:bienId IS NULL OR o.bien.id = :bienId)
              AND (:clientId IS NULL OR o.client.id = :clientId)
              AND (:agentId IS NULL OR o.bien.agent.id = :agentId)
            """)
    Page<Offre> rechercher(@Param("statut") StatutOffre statut,
                           @Param("bienId") Long bienId,
                           @Param("clientId") Long clientId,
                           @Param("agentId") Long agentId,
                           Pageable pageable);

    @Query("""
            SELECT COUNT(o) FROM Offre o
            WHERE o.statut IN :statuts
              AND (:agentId IS NULL OR o.bien.agent.id = :agentId)
            """)
    long compterOuvertes(@Param("statuts") Collection<StatutOffre> statuts, @Param("agentId") Long agentId);

    long countByClientIdAndStatutIn(Long clientId, Collection<StatutOffre> statuts);

    @Query("""
            SELECT o.statut, COUNT(o) FROM Offre o
            WHERE o.client.id = :clientId
            GROUP BY o.statut
            """)
    List<Object[]> compterParStatutClient(@Param("clientId") Long clientId);
}
