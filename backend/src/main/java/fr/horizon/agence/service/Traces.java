package fr.horizon.agence.service;

import fr.horizon.agence.domain.Journal;
import fr.horizon.agence.domain.Notification;
import fr.horizon.agence.domain.TypeNotification;
import fr.horizon.agence.domain.Utilisateur;
import fr.horizon.agence.repo.JournalRepository;
import fr.horizon.agence.repo.NotificationRepository;
import org.springframework.stereotype.Service;

@Service
public class Traces {

    private final JournalRepository journaux;
    private final NotificationRepository notifications;

    public Traces(JournalRepository journaux, NotificationRepository notifications) {
        this.journaux = journaux;
        this.notifications = notifications;
    }

    public void journal(Utilisateur auteur, String action, String cibleType, Long cibleId, String detail) {
        Journal journal = new Journal();
        journal.setAuteur(auteur);
        journal.setAction(action);
        journal.setCibleType(cibleType);
        journal.setCibleId(cibleId);
        journal.setDetail(detail);
        journaux.save(journal);
    }

    public void notifier(Utilisateur destinataire, TypeNotification type, String titre, String message) {
        if (destinataire == null || !destinataire.isActif()) {
            return;
        }
        Notification notification = new Notification();
        notification.setDestinataire(destinataire);
        notification.setType(type);
        notification.setTitre(titre);
        notification.setMessage(message);
        notifications.save(notification);
    }
}
