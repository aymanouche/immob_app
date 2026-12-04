package fr.horizon.agence.repo;

import fr.horizon.agence.domain.Client;
import fr.horizon.agence.domain.TypeClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findByCompteId(Long compteId);

    Optional<Client> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    @Query("""
            SELECT c FROM Client c
            WHERE (:q IS NULL OR LOWER(c.email) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(c.nom) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(c.prenom) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(c.telephone) LIKE LOWER(CONCAT('%', :q, '%')))
              AND (:type IS NULL OR c.type = :type)
              AND (:agentId IS NULL OR c.agentReferent.id = :agentId)
            """)
    Page<Client> rechercher(@Param("q") String q,
                            @Param("type") TypeClient type,
                            @Param("agentId") Long agentId,
                            Pageable pageable);
}
