package fr.horizon.agence.repo;

import fr.horizon.agence.domain.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByDestinataireId(Long destinataireId, Pageable pageable);

    long countByDestinataireIdAndLueIsFalse(Long destinataireId);

    @Modifying
    @Query("UPDATE Notification n SET n.lue = true WHERE n.destinataire.id = :id AND n.lue = false")
    int marquerToutesLues(@Param("id") Long id);
}
