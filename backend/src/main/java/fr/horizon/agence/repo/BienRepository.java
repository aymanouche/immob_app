package fr.horizon.agence.repo;

import fr.horizon.agence.domain.Bien;
import fr.horizon.agence.domain.StatutBien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface BienRepository extends JpaRepository<Bien, Long>, JpaSpecificationExecutor<Bien> {

    boolean existsByReference(String reference);

    @Query("SELECT DISTINCT b.ville FROM Bien b ORDER BY b.ville")
    List<String> villes();

    @Query("SELECT DISTINCT b.ville FROM Bien b WHERE b.statut IN :statuts ORDER BY b.ville")
    List<String> villesParStatuts(@Param("statuts") Collection<StatutBien> statuts);

    @Query("""
            SELECT b.statut, COUNT(b) FROM Bien b
            WHERE (:agentId IS NULL OR b.agent.id = :agentId)
            GROUP BY b.statut
            """)
    List<Object[]> compterParStatut(@Param("agentId") Long agentId);

    long countByStatut(StatutBien statut);

    long countByStatutAndAgentId(StatutBien statut, Long agentId);
}
