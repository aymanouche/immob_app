package fr.horizon.agence.service;

import fr.horizon.agence.domain.Notification;
import fr.horizon.agence.repo.NotificationRepository;
import fr.horizon.agence.security.Courant;
import fr.horizon.agence.web.IntrouvableException;
import fr.horizon.agence.web.MetierException;
import fr.horizon.agence.web.dto.PageReponse;
import fr.horizon.agence.web.dto.Requetes.NotificationResume;
import fr.horizon.agence.web.dto.Vues.NotificationReponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private final NotificationRepository notifications;

    public NotificationService(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @Transactional(readOnly = true)
    public PageReponse<NotificationReponse> lister(int page, int taille) {
        int p = Math.max(page, 0);
        int s = taille <= 0 ? 12 : Math.min(taille, 40);
        var resultat = notifications.findByDestinataireId(
                Courant.utilisateur().getId(),
                PageRequest.of(p, s, Sort.by(Sort.Direction.DESC, "creeLe")));
        return Pages.de(resultat, NotificationReponse::de);
    }

    @Transactional(readOnly = true)
    public NotificationResume compteur() {
        return new NotificationResume(notifications.countByDestinataireIdAndLueIsFalse(Courant.utilisateur().getId()));
    }

    @Transactional
    public NotificationReponse marquerLue(Long id) {
        Notification notification = notifications.findById(id)
                .orElseThrow(() -> new IntrouvableException("Notification introuvable."));
        if (!notification.getDestinataire().getId().equals(Courant.utilisateur().getId())) {
            throw new MetierException("Cette notification ne vous est pas destinée.", HttpStatus.FORBIDDEN);
        }
        notification.setLue(true);
        return NotificationReponse.de(notification);
    }

    @Transactional
    public void toutLire() {
        notifications.marquerToutesLues(Courant.utilisateur().getId());
    }
}
