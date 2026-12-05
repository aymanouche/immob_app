package fr.horizon.agence.service;

import fr.horizon.agence.domain.Bien;
import fr.horizon.agence.domain.Client;
import fr.horizon.agence.domain.Contrat;
import fr.horizon.agence.domain.Offre;
import fr.horizon.agence.domain.Role;
import fr.horizon.agence.domain.StatutBien;
import fr.horizon.agence.domain.StatutContrat;
import fr.horizon.agence.domain.StatutOffre;
import fr.horizon.agence.domain.TypeClient;
import fr.horizon.agence.domain.TypeNotification;
import fr.horizon.agence.domain.Utilisateur;
import fr.horizon.agence.repo.ContratRepository;
import fr.horizon.agence.repo.OffreRepository;
import fr.horizon.agence.security.Courant;
import fr.horizon.agence.web.IntrouvableException;
import fr.horizon.agence.web.MetierException;
import fr.horizon.agence.web.dto.PageReponse;
import fr.horizon.agence.web.dto.Requetes.OffreRequete;
import fr.horizon.agence.web.dto.Vues.OffreReponse;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Year;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
public class OffreService {

    static final Set<StatutOffre> OUVERTES = EnumSet.of(
            StatutOffre.SOUMISE, StatutOffre.EN_ETUDE, StatutOffre.CONTRE_PROPOSITION);
    private static final Set<String> TRIS = Set.of("creeLe", "montant", "dateExpiration", "statut");

    private final OffreRepository offres;
    private final ContratRepository contrats;
    private final BienService biens;
    private final ClientService clients;
    private final Traces traces;

    public OffreService(OffreRepository offres, ContratRepository contrats, BienService biens,
                        ClientService clients, Traces traces) {
        this.offres = offres;
        this.contrats = contrats;
        this.biens = biens;
        this.clients = clients;
        this.traces = traces;
    }

    @Transactional(readOnly = true)
    public PageReponse<OffreReponse> rechercher(StatutOffre statut, Long bienId, int page, int taille, String tri, String sens) {
        Utilisateur courant = Courant.utilisateur();
        Long clientId = null;
        Long agentId = null;
        if (courant.getRole() == Role.CLIENT) {
            clientId = clients.dossierDuCompte(courant.getId()).getId();
        } else if (courant.getRole() == Role.AGENT) {
            agentId = courant.getId();
        }
        Pageable pageable = Pages.demande(page, taille, tri, sens, "creeLe", TRIS);
        return Pages.de(offres.rechercher(statut, bienId, clientId, agentId, pageable), OffreReponse::de);
    }

    @Transactional
    public OffreReponse soumettre(OffreRequete requete) {
        Utilisateur courant = Courant.utilisateur();
        Bien bien = biens.trouver(requete.bienId());
        if (bien.getStatut() != StatutBien.PUBLIE) {
            throw new MetierException("Une offre ne peut être déposée que sur un bien publié, sans offre déjà retenue.");
        }
        Client client;
        if (courant.getRole() == Role.CLIENT) {
            client = clients.dossierDuCompte(courant.getId());
        } else {
            biens.exigerGestion(bien);
            if (requete.clientId() == null) {
                throw new MetierException("Choisissez le client porteur de l'offre.");
            }
            client = clients.trouver(requete.clientId());
        }
        if (client.getType() != TypeClient.ACHETEUR) {
            throw new MetierException("Seul un acheteur peut porter une offre.");
        }
        BigDecimal plancher = bien.getPrix().multiply(new BigDecimal("0.50")).setScale(2, RoundingMode.HALF_UP);
        if (requete.montant().compareTo(plancher) < 0) {
            throw new MetierException("Le montant est inférieur à 50 % du prix affiché (" + plancher + " DH).");
        }
        if (requete.dateExpiration().isAfter(LocalDate.now().plusDays(90))) {
            throw new MetierException("L'offre ne peut pas rester ouverte plus de 90 jours.");
        }
        if (offres.existsByBienIdAndClientIdAndStatutIn(bien.getId(), client.getId(), OUVERTES)) {
            throw new MetierException("Ce client a déjà une offre ouverte sur ce bien.");
        }
        Offre offre = new Offre();
        offre.setBien(bien);
        offre.setClient(client);
        offre.setMontant(requete.montant());
        offre.setDateExpiration(requete.dateExpiration());
        offre.setMessage(Pages.texte(requete.message()));
        offre.setStatut(StatutOffre.SOUMISE);
        offres.save(offre);
        traces.notifier(bien.getAgent(), TypeNotification.OFFRE, "Nouvelle offre",
                client.nomComplet() + " propose " + requete.montant() + " DH pour " + bien.getReference() + ".");
        traces.journal(courant, "DEPOT_OFFRE", "OFFRE", offre.getId(),
                bien.getReference() + " — " + requete.montant() + " DH");
        return OffreReponse.de(offre);
    }

    @Transactional
    public OffreReponse etudier(Long id) {
        Offre offre = chargerPourAgent(id);
        assurerNonExpiree(offre);
        if (offre.getStatut() != StatutOffre.SOUMISE) {
            throw new MetierException("Seule une offre soumise peut passer en étude.");
        }
        offre.setStatut(StatutOffre.EN_ETUDE);
        traces.journal(Courant.utilisateur(), "ETUDE_OFFRE", "OFFRE", offre.getId(), offre.getBien().getReference());
        return OffreReponse.de(offre);
    }

    @Transactional
    public OffreReponse contreProposer(Long id, BigDecimal montant) {
        Offre offre = chargerPourAgent(id);
        assurerNonExpiree(offre);
        if (offre.getStatut() != StatutOffre.SOUMISE && offre.getStatut() != StatutOffre.EN_ETUDE) {
            throw new MetierException("La contre-proposition se fait sur une offre encore ouverte, avant acceptation.");
        }
        if (montant.compareTo(offre.getMontant()) == 0) {
            throw new MetierException("La contre-proposition doit différer du montant proposé.");
        }
        offre.setMontantContre(montant);
        offre.setStatut(StatutOffre.CONTRE_PROPOSITION);
        if (offre.getClient().getCompte() != null) {
            traces.notifier(offre.getClient().getCompte(), TypeNotification.OFFRE, "Contre-proposition",
                    "L'agence propose " + montant + " DH pour " + offre.getBien().getTitre() + ".");
        }
        traces.journal(Courant.utilisateur(), "CONTRE_OFFRE", "OFFRE", offre.getId(), montant + " DH");
        return OffreReponse.de(offre);
    }

    @Transactional
    public OffreReponse accepter(Long id) {
        Offre offre = chargerPourAgent(id);
        assurerNonExpiree(offre);
        if (offre.getStatut() != StatutOffre.SOUMISE && offre.getStatut() != StatutOffre.EN_ETUDE) {
            throw new MetierException("Acceptez le montant du client, ou laissez-le accepter la contre-proposition.");
        }
        return retenir(offre, offre.getMontant());
    }

    @Transactional
    public OffreReponse accepterContre(Long id) {
        Offre offre = trouver(id);
        Utilisateur courant = Courant.utilisateur();
        if (courant.getRole() != Role.CLIENT) {
            throw new MetierException("La contre-proposition est acceptée par le client.", HttpStatus.FORBIDDEN);
        }
        Client dossier = clients.dossierDuCompte(courant.getId());
        if (!offre.getClient().getId().equals(dossier.getId())) {
            throw new MetierException("Cette offre ne vous appartient pas.", HttpStatus.FORBIDDEN);
        }
        if (offre.getStatut() != StatutOffre.CONTRE_PROPOSITION || offre.getMontantContre() == null) {
            throw new MetierException("Aucune contre-proposition n'est en attente.");
        }
        assurerNonExpiree(offre);
        return retenir(offre, offre.getMontantContre());
    }

    @Transactional
    public OffreReponse refuser(Long id, String motif) {
        Offre offre = chargerPourAgent(id);
        if (!OUVERTES.contains(offre.getStatut())) {
            throw new MetierException("Cette offre n'est plus ouverte.");
        }
        offre.setStatut(StatutOffre.REFUSEE);
        offre.setMotif(motif.trim());
        if (offre.getClient().getCompte() != null) {
            traces.notifier(offre.getClient().getCompte(), TypeNotification.OFFRE, "Offre refusée",
                    "Votre offre sur " + offre.getBien().getTitre() + " est refusée. Motif : " + motif.trim());
        }
        traces.journal(Courant.utilisateur(), "REFUS_OFFRE", "OFFRE", offre.getId(), motif.trim());
        return OffreReponse.de(offre);
    }

    @Transactional
    public OffreReponse retirer(Long id, String motif) {
        Offre offre = trouver(id);
        Client dossier = clients.dossierDuCompte(Courant.utilisateur().getId());
        if (!offre.getClient().getId().equals(dossier.getId())) {
            throw new MetierException("Cette offre ne vous appartient pas.", HttpStatus.FORBIDDEN);
        }
        if (!OUVERTES.contains(offre.getStatut())) {
            throw new MetierException("Cette offre n'est plus ouverte.");
        }
        offre.setStatut(StatutOffre.REFUSEE);
        offre.setMotif(motif.trim());
        traces.notifier(offre.getBien().getAgent(), TypeNotification.OFFRE, "Offre retirée",
                dossier.nomComplet() + " retire son offre sur " + offre.getBien().getReference() + ".");
        traces.journal(Courant.utilisateur(), "RETRAIT_OFFRE", "OFFRE", offre.getId(), motif.trim());
        return OffreReponse.de(offre);
    }

    private OffreReponse retenir(Offre offre, BigDecimal prixRetenu) {
        Bien bien = offre.getBien();
        if (bien.getStatut() != StatutBien.PUBLIE) {
            throw new MetierException("Le bien n'est plus disponible à la vente.");
        }
        if (contrats.existsByOffreId(offre.getId())) {
            throw new MetierException("Un contrat existe déjà pour cette offre.");
        }
        offre.setStatut(StatutOffre.ACCEPTEE);
        List<Offre> concurrentes = offres.findByBienIdAndStatutIn(bien.getId(), OUVERTES);
        for (Offre autre : concurrentes) {
            if (autre.getId().equals(offre.getId())) {
                continue;
            }
            autre.setStatut(StatutOffre.REFUSEE);
            autre.setMotif("Une autre offre a été retenue.");
            if (autre.getClient().getCompte() != null) {
                traces.notifier(autre.getClient().getCompte(), TypeNotification.OFFRE, "Offre non retenue",
                        "Une autre offre a été retenue pour " + bien.getTitre() + ".");
            }
        }
        bien.setStatut(StatutBien.SOUS_OFFRE);
        Contrat contrat = new Contrat();
        contrat.setReference(referenceContrat());
        contrat.setOffre(offre);
        contrat.setBien(bien);
        contrat.setClient(offre.getClient());
        contrat.setAgent(bien.getAgent());
        contrat.setStatut(StatutContrat.BROUILLON);
        contrat.setPrixFinal(prixRetenu);
        contrat.setConditions("Compromis de vente. Obtention du financement sous 45 jours. Dépôt de garantie de 5 % à la signature.");
        contrats.save(contrat);
        if (offre.getClient().getCompte() != null) {
            traces.notifier(offre.getClient().getCompte(), TypeNotification.OFFRE, "Offre acceptée",
                    "Votre offre sur " + bien.getTitre() + " est retenue. Le compromis " + contrat.getReference() + " est en préparation.");
        }
        traces.notifier(bien.getAgent(), TypeNotification.CONTRAT, "Compromis à préparer",
                contrat.getReference() + " — " + bien.getReference() + " à " + prixRetenu + " DH.");
        traces.journal(Courant.utilisateur(), "ACCEPTATION_OFFRE", "OFFRE", offre.getId(),
                bien.getReference() + " retenu à " + prixRetenu + " DH, contrat " + contrat.getReference());
        return OffreReponse.de(offre);
    }

    private void assurerNonExpiree(Offre offre) {
        if (offre.getDateExpiration().isBefore(LocalDate.now())) {
            throw new MetierException("Cette offre est échue. Refusez-la pour clôturer le dossier.");
        }
    }

    private Offre chargerPourAgent(Long id) {
        Offre offre = trouver(id);
        biens.exigerGestion(offre.getBien());
        return offre;
    }

    private Offre trouver(Long id) {
        return offres.findById(id).orElseThrow(() -> new IntrouvableException("Offre introuvable."));
    }

    private String referenceContrat() {
        int annee = Year.now().getValue();
        long numero = contrats.count() + 1;
        String reference;
        do {
            reference = "CT-" + annee + "-" + String.format("%04d", numero);
            numero++;
        } while (contrats.existsByReference(reference));
        return reference;
    }
}
