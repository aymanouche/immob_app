package fr.horizon.agence.repo;

import fr.horizon.agence.domain.Journal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JournalRepository extends JpaRepository<Journal, Long> {

    @Query("""
            SELECT j FROM Journal j
            WHERE (:auteurId IS NULL OR j.auteur.id = :auteurId)
              AND (:q IS NULL OR LOWER(j.detail) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(j.action) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(j.cibleType) LIKE LOWER(CONCAT('%', :q, '%')))
            """)
    Page<Journal> rechercher(@Param("q") String q, @Param("auteurId") Long auteurId, Pageable pageable);
}
