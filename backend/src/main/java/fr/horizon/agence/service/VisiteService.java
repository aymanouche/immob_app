package fr.horizon.agence.service;

import fr.horizon.agence.domain.Bien;
import fr.horizon.agence.domain.Client;
import fr.horizon.agence.domain.Role;
import fr.horizon.agence.domain.StatutBien;
import fr.horizon.agence.domain.StatutVisite;
import fr.horizon.agence.domain.TypeClient;
import fr.horizon.agence.domain.TypeNotification;
import fr.horizon.agence.domain.Utilisateur;
import fr.horizon.agence.domain.Visite;
import fr.horizon.agence.repo.VisiteRepository;
import fr.horizon.agence.security.Courant;
import fr.horizon.agence.web.IntrouvableException;
import fr.horizon.agence.web.MetierException;
import fr.horizon.agence.web.dto.PageReponse;
import fr.horizon.agence.web.dto.Requetes.VisiteRequete;
import fr.horizon.agence.web.dto.Vues.VisiteReponse;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class VisiteService {

    private static final Set<String> TRIS = Set.of("dateHeure", "creeLe", "statut");
    private static final List<StatutVisite> OCCUPE = List.of(StatutVisite.DEMANDEE, StatutVisite.CONFIRMEE);
    private static final List<StatutBien> VISITABLES = List.of(StatutBien.PUBLIE, StatutBien.SOUS_OFFRE);

    private final VisiteRepository visites;
    private final BienService biens;
    private final ClientService clients;
    private final Traces traces;

    public VisiteService(VisiteRepository visites, BienService biens, ClientService clients, Traces traces) {
        this.visites = visites;
        this.biens = biens;
        this.clients = clients;
        this.traces = traces;
    }

    @Transactional(readOnly = true)
    public PageReponse<VisiteReponse> rechercher(StatutVisite statut, Long bienId, int page, int taille, String tri, String sens) {
        Utilisateur courant = Courant.utilisateur();
        Long clientId = null;
        Long agentId = null;
        if (courant.getRole() == Role.CLIENT) {
            clientId = clients.dossierDuCompte(courant.getId()).getId();
        } else if (courant.getRole() == Role.AGENT) {
            agentId = courant.getId();
        }
        Pageable pageable = Pages.demande(page, taille, tri, sens, "dateHeure", TRIS);
        return Pages.de(visites.rechercher(statut, bienId, clientId, agentId, pageable), VisiteReponse::de);
    }

    @Transactional
    public VisiteReponse demander(VisiteRequete requete) {
        Utilisateur courant = Courant.utilisateur();
        Bien bien = biens.trouver(requete.bienId());
        if (!VISITABLES.contains(bien.getStatut())) {
            throw new MetierException("Les visites ne sont ouvertes que sur un bien publié.");
        }
        Client client;
        StatutVisite statut;
        if (courant.getRole() == Role.CLIENT) {
            client = clients.dossierDuCompte(courant.getId());
            if (client.getType() != TypeClient.ACHETEUR) {
                throw new MetierException("Seuls les dossiers acheteurs demandent une visite.");
            }
            statut = StatutVisite.DEMANDEE;
        } else {
            if (requete.clientId() == null) {
                throw new MetierException("Choisissez le client à recevoir.");
            }
            biens.exigerGestion(bien);
            client = clients.trouver(requete.clientId());
            statut = StatutVisite.CONFIRMEE;
        }
        if (visites.existsByBienIdAndClientIdAndStatutIn(bien.getId(), client.getId(), OCCUPE)) {
            throw new MetierException("Une visite est déjà en cours pour ce client sur ce bien.");
        }
        verifierCreneau(bien.getId(), requete.dateHeure(), -1L);
        Visite visite = new Visite();
        visite.setBien(bien);
        visite.setClient(client);
        visite.setAgent(bien.getAgent());
        visite.setDateHeure(requete.dateHeure());
        visite.setCommentaire(Pages.texte(requete.commentaire()));
        visite.setStatut(statut);
        visites.save(visite);
        if (statut == StatutVisite.DEMANDEE) {
            traces.notifier(bien.getAgent(), TypeNotification.VISITE, "Visite demandée",
                    client.nomComplet() + " souhaite visiter " + bien.getReference() + ".");
        } else if (client.getCompte() != null) {
            traces.notifier(client.getCompte(), TypeNotification.VISITE, "Visite planifiée",
                    "Un créneau est confirmé pour " + bien.getTitre() + ".");
        }
        traces.journal(courant, "CREATION_VISITE", "VISITE", visite.getId(),
                bien.getReference() + " — " + statut);
        return VisiteReponse.de(visite);
    }

    @Transactional
    public VisiteReponse confirmer(Long id) {
        Visite visite = chargerPourAgent(id);
        if (visite.getStatut() != StatutVisite.DEMANDEE) {
            throw new MetierException("Seule une demande en attente peut être confirmée.");
        }
        if (!visite.getDateHeure().isAfter(LocalDateTime.now())) {
            throw new MetierException("Le créneau est déjà passé.");
        }
        verifierCreneau(visite.getBien().getId(), visite.getDateHeure(), visite.getId());
        visite.setStatut(StatutVisite.CONFIRMEE);
        if (visite.getClient().getCompte() != null) {
            traces.notifier(visite.getClient().getCompte(), TypeNotification.VISITE, "Visite confirmée",
                    "Votre visite de " + visite.getBien().getTitre() + " est confirmée.");
        }
        traces.journal(Courant.utilisateur(), "CONFIRMATION_VISITE", "VISITE", visite.getId(),
                visite.getBien().getReference());
        return VisiteReponse.de(visite);
    }

    @Transactional
    public VisiteReponse realiser(Long id, String compteRendu) {
        Visite visite = chargerPourAgent(id);
        if (visite.getStatut() != StatutVisite.CONFIRMEE) {
            throw new MetierException("Seule une visite confirmée peut être clôturée.");
        }
        if (visite.getDateHeure().isAfter(LocalDateTime.now())) {
            throw new MetierException("La visite n'a pas encore eu lieu.");
        }
        visite.setCompteRendu(compteRendu.trim());
        visite.setStatut(StatutVisite.REALISEE);
        traces.journal(Courant.utilisateur(), "CLOTURE_VISITE", "VISITE", visite.getId(),
                visite.getBien().getReference());
        return VisiteReponse.de(visite);
    }

    @Transactional
    public VisiteReponse absence(Long id, String motif) {
        Visite visite = chargerPourAgent(id);
        if (visite.getStatut() != StatutVisite.CONFIRMEE) {
            throw new MetierException("L'absence se note sur une visite confirmée.");
        }
        if (visite.getDateHeure().isAfter(LocalDateTime.now())) {
            throw new MetierException("Le créneau n'est pas encore passé.");
        }
        visite.setMotif(motif.trim());
        visite.setStatut(StatutVisite.NON_PRESENTEE);
        traces.journal(Courant.utilisateur(), "ABSENCE_VISITE", "VISITE", visite.getId(), motif.trim());
        return VisiteReponse.de(visite);
    }

    @Transactional
    public VisiteReponse annuler(Long id, String motif) {
        Visite visite = trouver(id);
        Utilisateur courant = Courant.utilisateur();
        if (visite.getStatut() == StatutVisite.REALISEE || visite.getStatut() == StatutVisite.NON_PRESENTEE
                || visite.getStatut() == StatutVisite.ANNULEE) {
            throw new MetierException("Cette visite ne peut plus être annulée.");
        }
        if (courant.getRole() == Role.CLIENT) {
            Client dossier = clients.dossierDuCompte(courant.getId());
            if (!visite.getClient().getId().equals(dossier.getId())) {
                throw new MetierException("Cette visite ne vous concerne pas.", HttpStatus.FORBIDDEN);
            }
        } else {
            biens.exigerGestion(visite.getBien());
        }
        visite.setMotif(motif.trim());
        visite.setStatut(StatutVisite.ANNULEE);
        if (courant.getRole() == Role.CLIENT) {
            traces.notifier(visite.getAgent(), TypeNotification.VISITE, "Visite annulée",
                    visite.getClient().nomComplet() + " a annulé la visite de " + visite.getBien().getReference() + ".");
        } else if (visite.getClient().getCompte() != null) {
            traces.notifier(visite.getClient().getCompte(), TypeNotification.VISITE, "Visite annulée",
                    "La visite de " + visite.getBien().getTitre() + " est annulée. Motif : " + motif.trim());
        }
        traces.journal(courant, "ANNULATION_VISITE", "VISITE", visite.getId(), motif.trim());
        return VisiteReponse.de(visite);
    }

    private Visite chargerPourAgent(Long id) {
        Visite visite = trouver(id);
        biens.exigerGestion(visite.getBien());
        return visite;
    }

    private void verifierCreneau(Long bienId, LocalDateTime dateHeure, Long exclure) {
        boolean conflit = visites.chevauche(bienId, OCCUPE, dateHeure.minusMinutes(45), dateHeure.plusMinutes(45), exclure);
        if (conflit) {
            throw new MetierException("Un autre créneau est déjà pris sur ce bien, à moins de 45 minutes.");
        }
    }

    private Visite trouver(Long id) {
        return visites.findById(id).orElseThrow(() -> new IntrouvableException("Visite introuvable."));
    }
}
