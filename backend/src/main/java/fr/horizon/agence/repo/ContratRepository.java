package fr.horizon.agence.repo;

import fr.horizon.agence.domain.Contrat;
import fr.horizon.agence.domain.StatutContrat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Optional;

public interface ContratRepository extends JpaRepository<Contrat, Long> {

    boolean existsByClientId(Long clientId);

    boolean existsByReference(String reference);

    boolean existsByOffreId(Long offreId);

    Optional<Contrat> findByOffreId(Long offreId);

    @Query("""
            SELECT c FROM Contrat c
            WHERE (:statut IS NULL OR c.statut = :statut)
              AND (:clientId IS NULL OR c.client.id = :clientId)
              AND (:agentId IS NULL OR c.agent.id = :agentId)
            """)
    Page<Contrat> rechercher(@Param("statut") StatutContrat statut,
                             @Param("clientId") Long clientId,
                             @Param("agentId") Long agentId,
                             Pageable pageable);

    @Query("""
            SELECT COALESCE(SUM(c.prixFinal), 0) FROM Contrat c
            WHERE c.statut IN :statuts
              AND (:agentId IS NULL OR c.agent.id = :agentId)
            """)
    BigDecimal pipeline(@Param("statuts") Collection<StatutContrat> statuts, @Param("agentId") Long agentId);
}
