package fr.horizon.agence.repo;

import fr.horizon.agence.domain.StatutVisite;
import fr.horizon.agence.domain.Visite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface VisiteRepository extends JpaRepository<Visite, Long> {

    boolean existsByBienId(Long bienId);

    boolean existsByClientId(Long clientId);

    boolean existsByBienIdAndClientIdAndStatutIn(Long bienId, Long clientId, Collection<StatutVisite> statuts);

    @Query("""
            SELECT v FROM Visite v
            WHERE (:statut IS NULL OR v.statut = :statut)
              AND (:bienId IS NULL OR v.bien.id = :bienId)
              AND (:clientId IS NULL OR v.client.id = :clientId)
              AND (:agentId IS NULL OR v.agent.id = :agentId)
            """)
    Page<Visite> rechercher(@Param("statut") StatutVisite statut,
                            @Param("bienId") Long bienId,
                            @Param("clientId") Long clientId,
                            @Param("agentId") Long agentId,
                            Pageable pageable);

    @Query("""
            SELECT CASE WHEN COUNT(v) > 0 THEN true ELSE false END
            FROM Visite v
            WHERE v.bien.id = :bienId
              AND v.statut IN :statuts
              AND v.dateHeure BETWEEN :debut AND :fin
              AND v.id <> :exclure
            """)
    boolean chevauche(@Param("bienId") Long bienId,
                      @Param("statuts") Collection<StatutVisite> statuts,
                      @Param("debut") LocalDateTime debut,
                      @Param("fin") LocalDateTime fin,
                      @Param("exclure") Long exclure);

    @Query("""
            SELECT v.dateHeure FROM Visite v
            WHERE v.dateHeure >= :depuis
              AND (:agentId IS NULL OR v.agent.id = :agentId)
            """)
    List<LocalDateTime> datesDepuis(@Param("depuis") LocalDateTime depuis, @Param("agentId") Long agentId);

    long countByStatut(StatutVisite statut);

    long countByStatutAndAgentId(StatutVisite statut, Long agentId);

    long countByClientIdAndStatutInAndDateHeureAfter(Long clientId,
                                                     Collection<StatutVisite> statuts,
                                                     LocalDateTime date);
}
