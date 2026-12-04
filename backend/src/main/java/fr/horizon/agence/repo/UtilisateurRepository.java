package fr.horizon.agence.repo;

import fr.horizon.agence.domain.Role;
import fr.horizon.agence.domain.Utilisateur;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    long countByRoleAndActif(Role role, boolean actif);

    Optional<Utilisateur> findFirstByRoleAndActifOrderByIdAsc(Role role, boolean actif);

    @Query("""
            SELECT u FROM Utilisateur u
            WHERE (:q IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(u.nom) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(u.prenom) LIKE LOWER(CONCAT('%', :q, '%')))
              AND (:role IS NULL OR u.role = :role)
              AND (:actif IS NULL OR u.actif = :actif)
            """)
    Page<Utilisateur> rechercher(@Param("q") String q,
                                 @Param("role") Role role,
                                 @Param("actif") Boolean actif,
                                 Pageable pageable);
}
